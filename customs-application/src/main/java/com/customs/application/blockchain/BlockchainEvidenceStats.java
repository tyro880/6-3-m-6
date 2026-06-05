package com.customs.application.blockchain;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BlockchainEvidenceStats {

    private long totalCount;
    private long pendingCount;
    private long submittedCount;
    private long confirmedCount;
    private long failedCount;
    private long exhaustedCount;
    private int maxRetry;
}
