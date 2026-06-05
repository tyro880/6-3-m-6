package com.customs.api.controller;

import com.customs.api.dto.request.ClassifyHsRequest;
import com.customs.api.dto.request.ReviewClassificationRequest;
import com.customs.api.dto.response.HsClassificationResultResponse;
import com.customs.application.classification.AccuracyStatistics;
import com.customs.application.classification.HsClassificationAccuracyService;
import com.customs.application.classification.HsClassificationService;
import com.customs.common.dto.ApiResponse;
import com.customs.common.dto.PageResult;
import com.customs.domain.classification.entity.HsClassificationResult;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hs-classification")
public class HsClassificationController {

    private final HsClassificationService classificationService;
    private final HsClassificationAccuracyService accuracyService;

    public HsClassificationController(HsClassificationService classificationService,
                                      HsClassificationAccuracyService accuracyService) {
        this.classificationService = classificationService;
        this.accuracyService = accuracyService;
    }

    @PostMapping("/classify")
    public ApiResponse<HsClassificationResultResponse> classify(@RequestBody ClassifyHsRequest request) {
        HsClassificationResult result = classificationService.classify(
                request.getGoodsId(),
                request.getDescription(),
                request.getDescriptionEn(),
                request.getCategoryHint());
        return ApiResponse.success(HsClassificationResultResponse.from(result));
    }

    @GetMapping("/pending")
    public ApiResponse<PageResult<HsClassificationResultResponse>> listPending(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<HsClassificationResult> results = classificationService.listPending(PageRequest.of(page, size));
        List<HsClassificationResultResponse> content = results.getContent().stream()
                .map(HsClassificationResultResponse::from)
                .toList();
        PageResult<HsClassificationResultResponse> pageResult = new PageResult<>(
                content, results.getNumber(), results.getSize(),
                results.getTotalElements(), results.getTotalPages());
        return ApiResponse.success(pageResult);
    }

    @GetMapping("/{id}")
    public ApiResponse<HsClassificationResultResponse> getResult(@PathVariable UUID id) {
        HsClassificationResult result = classificationService.getResult(id);
        return ApiResponse.success(HsClassificationResultResponse.from(result));
    }

    @PostMapping("/{id}/review")
    public ApiResponse<HsClassificationResultResponse> review(
            @PathVariable UUID id,
            @Valid @RequestBody ReviewClassificationRequest request,
            Authentication authentication) {
        UUID reviewerId = UUID.fromString(authentication.getPrincipal().toString());

        HsClassificationResult result;
        if ("APPROVE".equalsIgnoreCase(request.getAction())) {
            if (request.getSelectedHsCode() == null || request.getSelectedHsCode().isBlank()) {
                return ApiResponse.error("selectedHsCode is required for approval");
            }
            result = classificationService.approve(id, request.getSelectedHsCode(), reviewerId);
        } else if ("REJECT".equalsIgnoreCase(request.getAction())) {
            result = classificationService.reject(id, reviewerId);
        } else {
            return ApiResponse.error("Invalid action: " + request.getAction());
        }

        return ApiResponse.success(HsClassificationResultResponse.from(result));
    }

    @GetMapping("/accuracy")
    public ApiResponse<AccuracyStatistics> getAccuracyStatistics(
            @RequestParam(defaultValue = "7") int days) {
        AccuracyStatistics stats = accuracyService.getAccuracyStatistics(days);
        return ApiResponse.success(stats);
    }
}
