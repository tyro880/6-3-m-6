package com.customs.api.controller;

import com.customs.api.dto.request.TaxCalculationRequest;
import com.customs.api.dto.response.TaxCalculationResponse;
import com.customs.application.tax.TaxCalculationService;
import com.customs.common.dto.ApiResponse;
import com.customs.domain.tax.entity.RcepRule;
import com.customs.domain.tax.entity.TaxCalculationRecord;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tax")
public class TaxCalculationController {

    private final TaxCalculationService taxCalculationService;

    public TaxCalculationController(TaxCalculationService taxCalculationService) {
        this.taxCalculationService = taxCalculationService;
    }

    @PostMapping("/calculate")
    public ApiResponse<Object> calculate(@RequestBody TaxCalculationRequest request) {
        if (request.getGoodsId() != null) {
            TaxCalculationRecord record = taxCalculationService.calculate(request.getGoodsId());
            return ApiResponse.success(TaxCalculationResponse.from(record));
        } else if (request.getDeclarationId() != null) {
            List<TaxCalculationRecord> records = taxCalculationService.calculateForDeclaration(request.getDeclarationId());
            List<TaxCalculationResponse> responses = records.stream()
                    .map(TaxCalculationResponse::from)
                    .toList();
            return ApiResponse.success(responses);
        }
        return ApiResponse.error("Either goodsId or declarationId is required");
    }

    @GetMapping("/calculation/{goodsId}")
    public ApiResponse<TaxCalculationResponse> getCalculation(@PathVariable UUID goodsId) {
        return taxCalculationService.getLatestCalculation(goodsId)
                .map(record -> ApiResponse.success(TaxCalculationResponse.from(record)))
                .orElse(ApiResponse.error(404, "No calculation found for goods: " + goodsId));
    }

    @GetMapping("/rcep/check")
    public ApiResponse<Map<String, Object>> checkRcepEligibility(
            @RequestParam String hsCode,
            @RequestParam String originCountry) {
        RcepRule rule = taxCalculationService.findApplicableRcepRule(hsCode, originCountry);
        boolean eligible = rule != null;
        Map<String, Object> result = Map.of(
                "eligible", eligible,
                "hsCode", hsCode,
                "originCountry", originCountry,
                "preferentialRate", eligible ? rule.getPreferentialRate() : 0,
                "ruleOfOrigin", eligible && rule.getRuleOfOrigin() != null ? rule.getRuleOfOrigin() : ""
        );
        return ApiResponse.success(result);
    }
}
