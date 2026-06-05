package com.customs.application.blockchain;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BlockchainEvidenceScheduledTask {

    private static final Logger log = LoggerFactory.getLogger(BlockchainEvidenceScheduledTask.class);

    private final BlockchainEvidenceService evidenceService;

    public BlockchainEvidenceScheduledTask(BlockchainEvidenceService evidenceService) {
        this.evidenceService = evidenceService;
    }

    @Scheduled(fixedDelayString = "${customs.blockchain.confirmation-poll-interval-ms:30000}")
    public void pollConfirmations() {
        try {
            evidenceService.confirmPendingEvidences();
        } catch (Exception e) {
            log.error("Error polling blockchain confirmations", e);
        }
    }

    @Scheduled(fixedDelayString = "${customs.blockchain.retry-interval-ms:60000}")
    public void retryFailed() {
        try {
            evidenceService.retryFailedEvidences();
        } catch (Exception e) {
            log.error("Error retrying failed blockchain evidences", e);
        }
    }
}
