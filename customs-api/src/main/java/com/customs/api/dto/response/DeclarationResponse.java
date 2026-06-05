package com.customs.api.dto.response;

import com.customs.common.enums.DeclarationState;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.entity.DeclarationGoods;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class DeclarationResponse {

    private UUID id;
    private String declarationNo;
    private DeclarationState status;
    private UUID purchaseOrderId;
    private String customsCode;
    private String portCode;
    private String ieFlag;
    private String tradeMode;
    private String transportMode;
    private String shipperName;
    private String consigneeName;
    private String consigneeCode;
    private String agentCode;
    private String agentName;
    private LocalDate declareDate;
    private BigDecimal totalValue;
    private String currency;
    private BigDecimal totalDuty;
    private BigDecimal totalTax;
    private BigDecimal totalWeightGross;
    private BigDecimal totalWeightNet;
    private Integer totalPackages;
    private LocalDateTime submittedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime releasedAt;
    private LocalDateTime createdAt;
    private List<GoodsResponse> goodsList;

    @Data
    @Builder
    public static class GoodsResponse {
        private UUID id;
        private Integer goodsNo;
        private String sku;
        private String itemName;
        private String itemNameEn;
        private String hsCode;
        private String specification;
        private BigDecimal quantity;
        private String unit;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private String currency;
        private String originCountry;
        private BigDecimal dutyRate;
        private BigDecimal dutyAmount;
        private BigDecimal weightGross;
        private BigDecimal weightNet;
    }

    public static DeclarationResponse from(Declaration decl) {
        List<GoodsResponse> goods = null;
        if (decl.getGoodsList() != null) {
            goods = decl.getGoodsList().stream().map(g -> GoodsResponse.builder()
                    .id(g.getId())
                    .goodsNo(g.getGoodsNo())
                    .sku(g.getSku())
                    .itemName(g.getItemName())
                    .itemNameEn(g.getItemNameEn())
                    .hsCode(g.getHsCode())
                    .specification(g.getSpecification())
                    .quantity(g.getQuantity())
                    .unit(g.getUnit())
                    .unitPrice(g.getUnitPrice())
                    .totalPrice(g.getTotalPrice())
                    .currency(g.getCurrency())
                    .originCountry(g.getOriginCountry())
                    .dutyRate(g.getDutyRate())
                    .dutyAmount(g.getDutyAmount())
                    .weightGross(g.getWeightGross())
                    .weightNet(g.getWeightNet())
                    .build()
            ).toList();
        }

        return DeclarationResponse.builder()
                .id(decl.getId())
                .declarationNo(decl.getDeclarationNo())
                .status(decl.getStatus())
                .purchaseOrderId(decl.getPurchaseOrderId())
                .customsCode(decl.getCustomsCode())
                .portCode(decl.getPortCode())
                .ieFlag(decl.getIeFlag())
                .tradeMode(decl.getTradeMode())
                .transportMode(decl.getTransportMode())
                .shipperName(decl.getShipperName())
                .consigneeName(decl.getConsigneeName())
                .consigneeCode(decl.getConsigneeCode())
                .agentCode(decl.getAgentCode())
                .agentName(decl.getAgentName())
                .declareDate(decl.getDeclareDate())
                .totalValue(decl.getTotalValue())
                .currency(decl.getCurrency())
                .totalDuty(decl.getTotalDuty())
                .totalTax(decl.getTotalTax())
                .totalWeightGross(decl.getTotalWeightGross())
                .totalWeightNet(decl.getTotalWeightNet())
                .totalPackages(decl.getTotalPackages())
                .submittedAt(decl.getSubmittedAt())
                .acceptedAt(decl.getAcceptedAt())
                .releasedAt(decl.getReleasedAt())
                .createdAt(decl.getCreatedAt())
                .goodsList(goods)
                .build();
    }
}
