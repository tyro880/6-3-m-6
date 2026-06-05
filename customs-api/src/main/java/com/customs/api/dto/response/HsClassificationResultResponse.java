package com.customs.api.dto.response;

import com.customs.domain.classification.entity.HsClassificationResult;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class HsClassificationResultResponse {

    private UUID id;
    private UUID goodsId;
    private String requestDescription;
    private String requestDescriptionEn;
    private String categoryHint;
    private String reviewStatus;
    private String selectedHsCode;
    private BigDecimal selectedConfidence;
    private UUID reviewedBy;
    private LocalDateTime reviewedAt;
    private String modelVersion;
    private String candidates;
    private LocalDateTime createdAt;

    public static HsClassificationResultResponse from(HsClassificationResult result) {
        return HsClassificationResultResponse.builder()
                .id(result.getId())
                .goodsId(result.getDeclarationGoodsId())
                .requestDescription(result.getRequestDescription())
                .requestDescriptionEn(result.getRequestDescriptionEn())
                .categoryHint(result.getCategoryHint())
                .reviewStatus(result.getReviewStatus().name())
                .selectedHsCode(result.getSelectedHsCode())
                .selectedConfidence(result.getSelectedConfidence())
                .reviewedBy(result.getReviewedBy())
                .reviewedAt(result.getReviewedAt())
                .modelVersion(result.getModelVersion())
                .candidates(result.getCandidates())
                .createdAt(result.getCreatedAt())
                .build();
    }
}
