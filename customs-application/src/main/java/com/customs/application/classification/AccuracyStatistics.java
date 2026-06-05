package com.customs.application.classification;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AccuracyStatistics {

    private int periodDays;
    private long totalClassified;
    private long totalReviewed;
    private long approvedCount;
    private long rejectedCount;
    private long pendingCount;
    private BigDecimal accuracyRate;
    private BigDecimal topOneAccuracyRate;
    private BigDecimal threshold;
    private boolean belowThreshold;
}
