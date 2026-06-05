package com.customs.api.controller;

import com.customs.application.purchaseorder.PurchaseOrderApplicationService;
import com.customs.common.dto.ApiResponse;
import com.customs.common.dto.PageResult;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.purchaseorder.entity.PurchaseOrder;
import com.customs.domain.purchaseorder.entity.PurchaseOrderLine;
import com.customs.api.dto.response.DeclarationResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderApplicationService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderApplicationService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @PostMapping
    public ApiResponse<PurchaseOrder> create(@Valid @RequestBody PurchaseOrder po) {
        return ApiResponse.success(purchaseOrderService.createPurchaseOrder(po));
    }

    @GetMapping
    public ApiResponse<PageResult<PurchaseOrder>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<PurchaseOrder> result = purchaseOrderService.listPurchaseOrders(PageRequest.of(page, size));
        return ApiResponse.success(PageResult.of(result.getContent(), page, size, result.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ApiResponse<PurchaseOrder> get(@PathVariable UUID id) {
        return ApiResponse.success(purchaseOrderService.getPurchaseOrder(id));
    }

    @PostMapping("/{id}/generate-declaration")
    public ApiResponse<DeclarationResponse> generateDeclaration(@PathVariable UUID id, Authentication auth) {
        UUID userId = UUID.fromString(auth.getPrincipal().toString());
        Declaration declaration = purchaseOrderService.generateDeclaration(id, userId);
        return ApiResponse.success(DeclarationResponse.from(declaration));
    }

    @PostMapping("/batch-generate")
    public ApiResponse<List<DeclarationResponse>> batchGenerate(@RequestBody List<UUID> poIds,
                                                                 Authentication auth) {
        UUID userId = UUID.fromString(auth.getPrincipal().toString());
        List<Declaration> declarations = purchaseOrderService.batchGenerateDeclarations(poIds, userId);
        return ApiResponse.success(declarations.stream().map(DeclarationResponse::from).toList());
    }
}
