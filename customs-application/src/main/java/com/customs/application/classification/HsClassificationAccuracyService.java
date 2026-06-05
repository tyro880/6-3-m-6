package com.customs.application.classification;

import com.customs.common.enums.ReviewStatus;
import com.customs.domain.classification.entity.HsClassificationResult;
import com.customs.domain.classification.repository.HsClassificationResultRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class HsClassificationAccuracyService {

    private static final Logger log = LoggerFactory.getLogger(HsClassificationAccuracyService.class);

    private final HsClassificationResultRepository resultRepository;
    private final ObjectMapper objectMapper;

    @Value("${customs.hs-classification.accuracy-threshold:0.85}")
    private double accuracyThreshold;

    @Value("${customs.hs-classification.alert-window-hours:24}")
    private int alertWindowHours;

    public HsClassificationAccuracyService(HsClassificationResultRepository resultRepository,
                                           ObjectMapper objectMapper) {
        this.resultRepository = resultRepository;
        this.objectMapper = objectMapper;
    }

    public AccuracyStatistics getAccuracyStatistics(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);

        long approved = resultRepository.countApprovedSince(since);
        long rejected = resultRepository.countRejectedSince(since);
        long reviewed = approved + rejected;
        long pending = resultRepository.countByReviewStatusAndCreatedAtAfter(ReviewStatus.PENDING, since);

        double accuracyRate = reviewed > 0 ? (double) approved / reviewed : 0.0;

        long topOneMatch = countTopOneAccurate(since);
        double topOneAccuracy = reviewed > 0 ? (double) topOneMatch / reviewed : 0.0;

        boolean belowThreshold = reviewed >= 10 && accuracyRate < accuracyThreshold;

        return AccuracyStatistics.builder()
                .periodDays(days)
                .totalClassified(reviewed + pending)
                .totalReviewed(reviewed)
                .approvedCount(approved)
                .rejectedCount(rejected)
                .pendingCount(pending)
                .accuracyRate(BigDecimal.valueOf(accuracyRate).setScale(4, RoundingMode.HALF_UP))
                .topOneAccuracyRate(BigDecimal.valueOf(topOneAccuracy).setScale(4, RoundingMode.HALF_UP))
                .threshold(BigDecimal.valueOf(accuracyThreshold))
                .belowThreshold(belowThreshold)
                .build();
    }

    @Scheduled(fixedDelayString = "${customs.hs-classification.accuracy-check-interval-ms:3600000}")
    public void checkAccuracyAndAlert() {
        LocalDateTime since = LocalDateTime.now().minusHours(alertWindowHours);

        long approved = resultRepository.countApprovedSince(since);
        long rejected = resultRepository.countRejectedSince(since);
        long reviewed = approved + rejected;

        if (reviewed < 10) {
            return;
        }

        double accuracyRate = (double) approved / reviewed;

        if (accuracyRate < accuracyThreshold) {
            log.warn("HS_CLASSIFICATION_ACCURACY_ALERT: Accuracy rate {}/{} = {:.2f}% is below threshold {:.2f}% " +
                            "in the last {} hours. Approved={}, Rejected={}. Model retraining or data review recommended.",
                    approved, reviewed,
                    accuracyRate * 100, accuracyThreshold * 100,
                    alertWindowHours, approved, rejected);
        } else {
            log.info("HS classification accuracy check passed: {}/{} = {:.2f}% (threshold: {:.2f}%)",
                    approved, reviewed, accuracyRate * 100, accuracyThreshold * 100);
        }
    }

    private long countTopOneAccurate(LocalDateTime since) {
        Page<HsClassificationResult> approvedPage = resultRepository.findByReviewStatus(
                ReviewStatus.APPROVED, PageRequest.of(0, 1000));

        long topOneMatch = 0;
        for (HsClassificationResult result : approvedPage.getContent()) {
            if (result.getCreatedAt() != null && result.getCreatedAt().isBefore(since)) continue;
            if (result.getSelectedHsCode() == null || result.getCandidates() == null) continue;

            try {
                List<Map<String, Object>> candidates = objectMapper.readValue(
                        result.getCandidates(), new TypeReference<>() {});
                if (!candidates.isEmpty()) {
                    String topHsCode = (String) candidates.get(0).get("hsCode");
                    if (result.getSelectedHsCode().equals(topHsCode)) {
                        topOneMatch++;
                    }
                }
            } catch (Exception e) {
                log.debug("Failed to parse candidates for result {}", result.getId());
            }
        }
        return topOneMatch;
    }
}
