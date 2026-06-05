package com.customs.api.controller;

import com.customs.application.warehouse.WarehouseApplicationService;
import com.customs.api.dto.response.DeclarationResponse;
import com.customs.common.dto.ApiResponse;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.warehouse.entity.OutboundOrder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/warehouse/outbound")
public class WarehouseController {

    private final WarehouseApplicationService warehouseService;

    public WarehouseController(WarehouseApplicationService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @PostMapping
    public ApiResponse<OutboundOrder> create(@RequestBody OutboundOrder order) {
        return ApiResponse.success(warehouseService.createOutboundOrder(order));
    }

    @PostMapping("/{id}/link-declaration/{declarationId}")
    public ApiResponse<Void> linkToDeclaration(@PathVariable UUID id, @PathVariable UUID declarationId) {
        warehouseService.linkToDeclaration(id, declarationId);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/populate-goods/{declarationId}")
    public ApiResponse<DeclarationResponse> populateGoods(@PathVariable UUID id,
                                                           @PathVariable UUID declarationId) {
        Declaration declaration = warehouseService.populateGoodsFromOutbound(id, declarationId);
        return ApiResponse.success(DeclarationResponse.from(declaration));
    }
}
