package com.customs.api.controller;

import com.customs.api.dto.request.RcepRuleRequest;
import com.customs.api.dto.response.RcepRuleResponse;
import com.customs.application.tax.RcepRuleService;
import com.customs.common.dto.ApiResponse;
import com.customs.common.dto.PageResult;
import com.customs.domain.tax.entity.RcepRule;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rcep-rules")
public class RcepRuleController {

    private final RcepRuleService rcepRuleService;

    public RcepRuleController(RcepRuleService rcepRuleService) {
        this.rcepRuleService = rcepRuleService;
    }

    @GetMapping
    public ApiResponse<PageResult<RcepRuleResponse>> listRules(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<RcepRule> rules = rcepRuleService.listActiveRules(PageRequest.of(page, size));
        List<RcepRuleResponse> content = rules.getContent().stream()
                .map(RcepRuleResponse::from)
                .toList();
        PageResult<RcepRuleResponse> result = new PageResult<>(
                content, rules.getNumber(), rules.getSize(),
                rules.getTotalElements(), rules.getTotalPages());
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<RcepRuleResponse> getRule(@PathVariable UUID id) {
        RcepRule rule = rcepRuleService.getRule(id);
        return ApiResponse.success(RcepRuleResponse.from(rule));
    }

    @PostMapping
    public ApiResponse<RcepRuleResponse> createRule(@Valid @RequestBody RcepRuleRequest request) {
        RcepRule rule = rcepRuleService.createRule(request.toEntity());
        return ApiResponse.success(RcepRuleResponse.from(rule));
    }

    @PutMapping("/{id}")
    public ApiResponse<RcepRuleResponse> updateRule(@PathVariable UUID id,
                                                     @Valid @RequestBody RcepRuleRequest request) {
        RcepRule rule = rcepRuleService.updateRule(id, request.toEntity());
        return ApiResponse.success(RcepRuleResponse.from(rule));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteRule(@PathVariable UUID id) {
        rcepRuleService.deleteRule(id);
        return ApiResponse.success();
    }

    @PostMapping("/import")
    public ApiResponse<List<RcepRuleResponse>> importRules(@Valid @RequestBody List<RcepRuleRequest> requests) {
        List<RcepRule> rules = requests.stream()
                .map(RcepRuleRequest::toEntity)
                .toList();
        List<RcepRule> saved = rcepRuleService.importRules(rules);
        List<RcepRuleResponse> responses = saved.stream()
                .map(RcepRuleResponse::from)
                .toList();
        return ApiResponse.success(responses);
    }
}
