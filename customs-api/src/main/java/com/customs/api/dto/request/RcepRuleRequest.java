package com.customs.api.dto.request;

import com.customs.domain.tax.entity.RcepRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RcepRuleRequest {

    @NotBlank
    private String hsCodePrefix;

    @NotBlank
    private String originCountry;

    private String destinationCountry = "CN";

    @NotNull
    private BigDecimal preferentialRate;

    private BigDecimal mfnRate;

    private String ruleOfOrigin;

    @NotNull
    private LocalDate effectiveDate;

    private LocalDate expiryDate;

    private String rcepAnnex;

    private Boolean isActive = true;

    public RcepRule toEntity() {
        return RcepRule.builder()
                .hsCodePrefix(hsCodePrefix)
                .originCountry(originCountry)
                .destinationCountry(destinationCountry)
                .preferentialRate(preferentialRate)
                .mfnRate(mfnRate)
                .ruleOfOrigin(ruleOfOrigin)
                .effectiveDate(effectiveDate)
                .expiryDate(expiryDate)
                .rcepAnnex(rcepAnnex)
                .isActive(isActive)
                .build();
    }
}
