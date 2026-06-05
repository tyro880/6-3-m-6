package com.customs.api.dto.response;

import com.customs.domain.tax.entity.RcepRule;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class RcepRuleResponse {

    private UUID id;
    private String hsCodePrefix;
    private String originCountry;
    private String destinationCountry;
    private BigDecimal preferentialRate;
    private BigDecimal mfnRate;
    private String ruleOfOrigin;
    private LocalDate effectiveDate;
    private LocalDate expiryDate;
    private String rcepAnnex;
    private Boolean isActive;

    public static RcepRuleResponse from(RcepRule rule) {
        return RcepRuleResponse.builder()
                .id(rule.getId())
                .hsCodePrefix(rule.getHsCodePrefix())
                .originCountry(rule.getOriginCountry())
                .destinationCountry(rule.getDestinationCountry())
                .preferentialRate(rule.getPreferentialRate())
                .mfnRate(rule.getMfnRate())
                .ruleOfOrigin(rule.getRuleOfOrigin())
                .effectiveDate(rule.getEffectiveDate())
                .expiryDate(rule.getExpiryDate())
                .rcepAnnex(rule.getRcepAnnex())
                .isActive(rule.getIsActive())
                .build();
    }
}
