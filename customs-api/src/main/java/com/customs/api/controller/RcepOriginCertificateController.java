package com.customs.api.controller;

import com.customs.api.dto.request.RcepOriginCertificateRequest;
import com.customs.application.tax.OriginVerificationResult;
import com.customs.application.tax.RcepOriginVerificationService;
import com.customs.common.dto.ApiResponse;
import com.customs.domain.tax.entity.RcepOriginCertificate;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rcep-origin")
public class RcepOriginCertificateController {

    private final RcepOriginVerificationService verificationService;

    public RcepOriginCertificateController(RcepOriginVerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @PostMapping("/certificate")
    public ApiResponse<RcepOriginCertificate> submitCertificate(
            @Valid @RequestBody RcepOriginCertificateRequest request) {
        RcepOriginCertificate cert = RcepOriginCertificate.builder()
                .declarationGoodsId(request.getDeclarationGoodsId())
                .certificateNo(request.getCertificateNo())
                .issuingCountry(request.getIssuingCountry())
                .issuingAuthority(request.getIssuingAuthority())
                .issueDate(request.getIssueDate())
                .expiryDate(request.getExpiryDate())
                .exporterName(request.getExporterName())
                .producerName(request.getProducerName())
                .hsCode(request.getHsCode())
                .originCriterion(request.getOriginCriterion())
                .fobValue(request.getFobValue())
                .nonOriginatingValue(request.getNonOriginatingValue())
                .rvcPercentage(request.getRvcPercentage())
                .rvcMethod(request.getRvcMethod())
                .build();

        RcepOriginCertificate saved = verificationService.submitCertificate(cert);
        return ApiResponse.success(saved);
    }

    @PostMapping("/certificate/{id}/verify")
    public ApiResponse<OriginVerificationResult> verifyCertificate(@PathVariable UUID id) {
        OriginVerificationResult result = verificationService.verifyCertificate(id);
        return ApiResponse.success(result);
    }

    @PostMapping("/certificate/{id}/rvc")
    public ApiResponse<RcepOriginCertificate> calculateRvc(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> params) {
        String method = (String) params.get("method");
        BigDecimal fobValue = new BigDecimal(params.get("fobValue").toString());
        BigDecimal valueParam = new BigDecimal(params.get("value").toString());

        RcepOriginCertificate cert = verificationService.calculateAndSetRvc(id, method, fobValue, valueParam);
        return ApiResponse.success(cert);
    }

    @GetMapping("/rvc/calculate")
    public ApiResponse<Map<String, Object>> previewRvcCalculation(
            @RequestParam String method,
            @RequestParam BigDecimal fobValue,
            @RequestParam BigDecimal value) {
        BigDecimal rvc;
        if ("BUILD_DOWN".equalsIgnoreCase(method)) {
            rvc = verificationService.calculateRvcBuildDown(fobValue, value);
        } else {
            rvc = verificationService.calculateRvcBuildUp(fobValue, value);
        }

        BigDecimal threshold = new BigDecimal("0.40");
        boolean meetsThreshold = rvc.compareTo(threshold) >= 0;

        return ApiResponse.success(Map.of(
                "method", method,
                "fobValue", fobValue,
                "rvcPercentage", rvc,
                "rvcPercent", rvc.multiply(new BigDecimal("100")).setScale(2),
                "meetsThreshold", meetsThreshold,
                "thresholdPercent", "40.00"
        ));
    }
}
