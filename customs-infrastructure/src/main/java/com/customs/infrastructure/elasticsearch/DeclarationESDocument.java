package com.customs.infrastructure.elasticsearch;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class DeclarationESDocument {

    private String id;
    private String tenantId;
    private String declarationNo;
    private String status;
    private String customsCode;
    private String portCode;
    private String ieFlag;
    private String tradeMode;
    private String consigneeName;
    private String agentName;
    private LocalDate declareDate;
    private BigDecimal totalValue;
    private String currency;
    private BigDecimal totalWeightGross;
    private LocalDateTime submittedAt;
    private LocalDateTime releasedAt;
    private LocalDateTime createdAt;
    private String purchaseOrderNo;
    private String createdBy;
    private List<GoodsDoc> goods;

    @Data
    @Builder
    public static class GoodsDoc {
        private Integer goodsNo;
        private String itemName;
        private String itemNameEn;
        private String hsCode;
        private String sku;
        private BigDecimal quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private String originCountry;
        private BigDecimal dutyAmount;
    }
}
