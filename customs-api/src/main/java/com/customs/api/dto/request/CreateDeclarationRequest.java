package com.customs.api.dto.request;

import com.customs.domain.declaration.entity.Declaration;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateDeclarationRequest {

    private String customsCode;
    private String portCode;
    private String ieFlag;
    private String tradeMode;
    private String transportMode;
    private String shipperName;
    @NotBlank(message = "Consignee name is required")
    private String consigneeName;
    private String consigneeCode;
    private String agentCode;
    private String agentName;
    private LocalDate declareDate;
    private BigDecimal totalValue;
    private String currency;
    private BigDecimal totalWeightGross;
    private BigDecimal totalWeightNet;
    private Integer totalPackages;

    public Declaration toEntity() {
        return Declaration.builder()
                .customsCode(customsCode)
                .portCode(portCode)
                .ieFlag(ieFlag != null ? ieFlag : "I")
                .tradeMode(tradeMode)
                .transportMode(transportMode)
                .shipperName(shipperName)
                .consigneeName(consigneeName)
                .consigneeCode(consigneeCode)
                .agentCode(agentCode)
                .agentName(agentName)
                .declareDate(declareDate != null ? declareDate : LocalDate.now())
                .totalValue(totalValue)
                .currency(currency != null ? currency : "CNY")
                .totalWeightGross(totalWeightGross)
                .totalWeightNet(totalWeightNet)
                .totalPackages(totalPackages)
                .build();
    }
}
