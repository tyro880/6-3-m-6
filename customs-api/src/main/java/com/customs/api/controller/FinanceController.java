package com.customs.api.controller;

import com.customs.application.finance.DutyAllocationService;
import com.customs.common.dto.ApiResponse;
import com.customs.common.enums.DutyAllocationType;
import com.customs.domain.finance.entity.DutyRecord;
import com.customs.domain.finance.repository.DutyRecordRepository;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/finance/duty-allocation")
public class FinanceController {

    private final DutyAllocationService dutyAllocationService;
    private final DutyRecordRepository dutyRecordRepository;

    public FinanceController(DutyAllocationService dutyAllocationService,
                             DutyRecordRepository dutyRecordRepository) {
        this.dutyAllocationService = dutyAllocationService;
        this.dutyRecordRepository = dutyRecordRepository;
    }

    @PostMapping
    public ApiResponse<DutyRecord> allocate(@RequestParam UUID declarationId,
                                             @RequestParam DutyAllocationType type) {
        DutyRecord record = dutyAllocationService.allocateDuties(declarationId, type);
        return ApiResponse.success(record);
    }

    @GetMapping("/{declarationId}")
    public ApiResponse<DutyRecord> get(@PathVariable UUID declarationId) {
        DutyRecord record = dutyRecordRepository.findByDeclarationIdWithAllocations(declarationId)
                .orElse(null);
        return ApiResponse.success(record);
    }
}
