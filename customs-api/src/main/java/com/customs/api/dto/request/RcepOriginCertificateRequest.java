package com.customs.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class RcepOriginCertificateRequest {

    private UUID declarationGoodsId;

    @NotBlank
    private String certificateNo;

    @NotBlank
    private String issuingCountry;

    private String issuingAuthority;

    @NotNull
    private LocalDate issueDate;

    private LocalDate expiryDate;

    private String exporterName;

    private String producerName;

    @NotBlank
    private String hsCode;

    @NotBlank
    private String originCriterion;

    private BigDecimal fobValue;

    private BigDecimal nonOriginatingValue;

    private BigDecimal rvcPercentage;

    private String rvcMethod;
}
