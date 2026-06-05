package com.customs.api.dto.response;

import com.customs.domain.blockchain.entity.BlockchainEvidence;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class BlockchainEvidenceResponse {

    private UUID id;
    private UUID declarationId;
    private String eventType;
    private String dataHash;
    private String txHash;
    private Long blockNumber;
    private LocalDateTime chainTimestamp;
    private String contractAddress;
    private String status;
    private Integer retryCount;
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;

    public static BlockchainEvidenceResponse from(BlockchainEvidence evidence) {
        return BlockchainEvidenceResponse.builder()
                .id(evidence.getId())
                .declarationId(evidence.getDeclarationId())
                .eventType(evidence.getEventType().name())
                .dataHash(evidence.getDataHash())
                .txHash(evidence.getTxHash())
                .blockNumber(evidence.getBlockNumber())
                .chainTimestamp(evidence.getChainTimestamp())
                .contractAddress(evidence.getContractAddress())
                .status(evidence.getStatus().name())
                .retryCount(evidence.getRetryCount())
                .createdAt(evidence.getCreatedAt())
                .confirmedAt(evidence.getConfirmedAt())
                .build();
    }
}
