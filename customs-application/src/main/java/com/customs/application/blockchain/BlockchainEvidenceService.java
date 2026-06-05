package com.customs.application.blockchain;

import com.customs.common.enums.BlockchainEvidenceStatus;
import com.customs.common.enums.EvidenceEventType;
import com.customs.domain.blockchain.entity.BlockchainEvidence;
import com.customs.domain.blockchain.repository.BlockchainEvidenceRepository;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.repository.DeclarationRepository;
import com.customs.infrastructure.blockchain.BlockchainClient;
import com.customs.infrastructure.blockchain.EvidenceHashGenerator;
import com.customs.infrastructure.blockchain.dto.BlockchainSubmitResult;
import com.customs.infrastructure.blockchain.dto.BlockchainTxReceipt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class BlockchainEvidenceService {

    private static final Logger log = LoggerFactory.getLogger(BlockchainEvidenceService.class);
    private static final int MAX_RETRY = 3;

    private final BlockchainClient blockchainClient;
    private final BlockchainEvidenceRepository evidenceRepository;
    private final DeclarationRepository declarationRepository;
    private final EvidenceHashGenerator hashGenerator;

    public BlockchainEvidenceService(BlockchainClient blockchainClient,
                                     BlockchainEvidenceRepository evidenceRepository,
                                     DeclarationRepository declarationRepository,
                                     EvidenceHashGenerator hashGenerator) {
        this.blockchainClient = blockchainClient;
        this.evidenceRepository = evidenceRepository;
        this.declarationRepository = declarationRepository;
        this.hashGenerator = hashGenerator;
    }

    @Transactional
    public BlockchainEvidence storeEvidence(UUID declarationId, EvidenceEventType eventType) {
        if (evidenceRepository.existsByDeclarationIdAndEventType(declarationId, eventType)) {
            log.info("Evidence already exists for declaration {} event {}", declarationId, eventType);
            return evidenceRepository.findByDeclarationIdAndEventType(declarationId, eventType).orElse(null);
        }

        Declaration declaration = declarationRepository.findById(declarationId).orElse(null);
        if (declaration == null) {
            log.error("Declaration not found for blockchain evidence: {}", declarationId);
            return null;
        }

        String dataHash = hashGenerator.generateHash(declaration, eventType);
        String snapshot = hashGenerator.generateSnapshot(declaration, eventType);

        BlockchainEvidence evidence = BlockchainEvidence.builder()
                .declarationId(declarationId)
                .eventType(eventType)
                .dataHash(dataHash)
                .rawDataSnapshot(snapshot)
                .status(BlockchainEvidenceStatus.PENDING)
                .build();

        evidence = evidenceRepository.save(evidence);

        BlockchainSubmitResult result = blockchainClient.submitEvidence(
                dataHash, eventType.name(), declarationId.toString());

        if (result.isSuccess()) {
            evidence.setTxHash(result.getTxHash());
            evidence.setStatus(BlockchainEvidenceStatus.SUBMITTED);
            log.info("Blockchain evidence submitted: declaration={}, event={}, txHash={}",
                    declarationId, eventType, result.getTxHash());
        } else {
            evidence.setStatus(BlockchainEvidenceStatus.FAILED);
            evidence.setErrorMessage(result.getErrorMessage());
            evidence.setRetryCount(1);
            log.error("Blockchain evidence submission failed: declaration={}, event={}, error={}",
                    declarationId, eventType, result.getErrorMessage());
        }

        return evidenceRepository.save(evidence);
    }

    public List<BlockchainEvidence> getEvidenceChain(UUID declarationId) {
        return evidenceRepository.findByDeclarationIdOrderByCreatedAtAsc(declarationId);
    }

    @Transactional
    public boolean verifyEvidence(UUID evidenceId) {
        BlockchainEvidence evidence = evidenceRepository.findById(evidenceId).orElse(null);
        if (evidence == null || evidence.getTxHash() == null) {
            return false;
        }
        return blockchainClient.verifyEvidence(evidence.getTxHash(), evidence.getDataHash());
    }

    @Transactional
    public void confirmPendingEvidences() {
        List<BlockchainEvidence> submitted = evidenceRepository.findByStatus(BlockchainEvidenceStatus.SUBMITTED);
        for (BlockchainEvidence evidence : submitted) {
            BlockchainTxReceipt receipt = blockchainClient.getTransactionReceipt(evidence.getTxHash());
            if (receipt != null && receipt.getStatus() == 1) {
                evidence.setBlockNumber(receipt.getBlockNumber());
                evidence.setChainTimestamp(LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(receipt.getTimestamp()), ZoneId.systemDefault()));
                evidence.setContractAddress(receipt.getContractAddress());
                evidence.setStatus(BlockchainEvidenceStatus.CONFIRMED);
                evidence.setConfirmedAt(LocalDateTime.now());
                evidenceRepository.save(evidence);
                log.info("Blockchain evidence confirmed: id={}, block={}",
                        evidence.getId(), receipt.getBlockNumber());
            }
        }
    }

    @Transactional
    public void retryFailedEvidences() {
        List<BlockchainEvidence> failed = evidenceRepository.findByStatus(BlockchainEvidenceStatus.FAILED);
        for (BlockchainEvidence evidence : failed) {
            if (evidence.getRetryCount() >= MAX_RETRY) {
                log.warn("Blockchain evidence {} exceeded max retry ({}), skipping. Declaration={}, Event={}",
                        evidence.getId(), MAX_RETRY, evidence.getDeclarationId(), evidence.getEventType());
                continue;
            }

            log.info("Retrying blockchain evidence submission: id={}, attempt={}/{}",
                    evidence.getId(), evidence.getRetryCount() + 1, MAX_RETRY);

            BlockchainSubmitResult result = blockchainClient.submitEvidence(
                    evidence.getDataHash(), evidence.getEventType().name(),
                    evidence.getDeclarationId().toString());

            if (result.isSuccess()) {
                evidence.setTxHash(result.getTxHash());
                evidence.setStatus(BlockchainEvidenceStatus.SUBMITTED);
                evidence.setErrorMessage(null);
                log.info("Retry successful for evidence {}, txHash={}", evidence.getId(), result.getTxHash());
            } else {
                evidence.setRetryCount(evidence.getRetryCount() + 1);
                evidence.setErrorMessage(result.getErrorMessage());
                if (evidence.getRetryCount() >= MAX_RETRY) {
                    log.error("BLOCKCHAIN_EVIDENCE_EXHAUSTED: Evidence {} failed all {} retries. " +
                                    "Declaration={}, Event={}, LastError={}",
                            evidence.getId(), MAX_RETRY,
                            evidence.getDeclarationId(), evidence.getEventType(),
                            result.getErrorMessage());
                }
            }
            evidenceRepository.save(evidence);
        }
    }

    @Transactional
    public BlockchainEvidence handleStatusCallback(String txHash, int status, long blockNumber, long timestamp) {
        List<BlockchainEvidence> evidences = evidenceRepository.findByStatus(BlockchainEvidenceStatus.SUBMITTED);
        BlockchainEvidence target = evidences.stream()
                .filter(e -> txHash.equals(e.getTxHash()))
                .findFirst()
                .orElse(null);

        if (target == null) {
            log.warn("Received blockchain callback for unknown txHash: {}", txHash);
            return null;
        }

        if (status == 1) {
            target.setBlockNumber(blockNumber);
            target.setChainTimestamp(LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(timestamp), ZoneId.systemDefault()));
            target.setStatus(BlockchainEvidenceStatus.CONFIRMED);
            target.setConfirmedAt(LocalDateTime.now());
            log.info("Blockchain evidence confirmed via callback: id={}, txHash={}, block={}",
                    target.getId(), txHash, blockNumber);
        } else {
            target.setStatus(BlockchainEvidenceStatus.FAILED);
            target.setErrorMessage("Chain reported failure status: " + status);
            target.setRetryCount(target.getRetryCount() + 1);
            log.error("Blockchain evidence failed via callback: id={}, txHash={}, status={}",
                    target.getId(), txHash, status);
        }

        return evidenceRepository.save(target);
    }

    @Transactional
    public BlockchainEvidence recheckEvidenceStatus(UUID evidenceId) {
        BlockchainEvidence evidence = evidenceRepository.findById(evidenceId).orElse(null);
        if (evidence == null) {
            log.warn("Evidence not found for recheck: {}", evidenceId);
            return null;
        }

        if (evidence.getStatus() == BlockchainEvidenceStatus.CONFIRMED) {
            return evidence;
        }

        if (evidence.getTxHash() == null) {
            log.warn("Cannot recheck evidence {} without txHash", evidenceId);
            return evidence;
        }

        BlockchainTxReceipt receipt = blockchainClient.getTransactionReceipt(evidence.getTxHash());
        if (receipt != null && receipt.getStatus() == 1) {
            evidence.setBlockNumber(receipt.getBlockNumber());
            evidence.setChainTimestamp(LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(receipt.getTimestamp()), ZoneId.systemDefault()));
            evidence.setContractAddress(receipt.getContractAddress());
            evidence.setStatus(BlockchainEvidenceStatus.CONFIRMED);
            evidence.setConfirmedAt(LocalDateTime.now());
            evidenceRepository.save(evidence);
            log.info("Evidence {} confirmed via recheck, block={}", evidenceId, receipt.getBlockNumber());
        } else if (receipt != null && receipt.getStatus() != 0) {
            evidence.setStatus(BlockchainEvidenceStatus.FAILED);
            evidence.setErrorMessage("Recheck found failed transaction on chain");
            evidenceRepository.save(evidence);
        }

        return evidence;
    }

    public BlockchainEvidenceStats getStats() {
        long pending = evidenceRepository.findByStatus(BlockchainEvidenceStatus.PENDING).size();
        long submitted = evidenceRepository.findByStatus(BlockchainEvidenceStatus.SUBMITTED).size();
        long confirmed = evidenceRepository.findByStatus(BlockchainEvidenceStatus.CONFIRMED).size();
        long failed = evidenceRepository.findByStatus(BlockchainEvidenceStatus.FAILED).size();
        long total = pending + submitted + confirmed + failed;
        long exhausted = evidenceRepository.findByStatus(BlockchainEvidenceStatus.FAILED).stream()
                .filter(e -> e.getRetryCount() >= MAX_RETRY)
                .count();

        return BlockchainEvidenceStats.builder()
                .totalCount(total)
                .pendingCount(pending)
                .submittedCount(submitted)
                .confirmedCount(confirmed)
                .failedCount(failed)
                .exhaustedCount(exhausted)
                .maxRetry(MAX_RETRY)
                .build();
    }
}
