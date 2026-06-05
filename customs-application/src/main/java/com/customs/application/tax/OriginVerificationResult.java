package com.customs.application.tax;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class OriginVerificationResult {

    private UUID certificateId;
    private boolean passed;
    private List<String> errors;
    private List<String> warnings;
    private BigDecimal rvcPercentage;
    private String rvcMethod;
    private String originCriterion;
}
