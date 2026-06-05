package com.customs.api.dto.response;

import com.customs.domain.tax.entity.TaxCalculationRecord;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class TaxCalculationResponse {

    private UUID id;
    private UUID goodsId;
    private String hsCode;
    private String originCountry;
    private String destinationCountry;
    private BigDecimal goodsValue;
    private String goodsCurrency;
    private BigDecimal exchangeRate;
    private BigDecimal goodsValueCny;
    private BigDecimal mfnDutyRate;
    private boolean rcepApplicable;
    private BigDecimal appliedDutyRate;
    private BigDecimal dutyAmount;
    private BigDecimal vatRate;
    private BigDecimal vatAmount;
    private BigDecimal consumptionTaxRate;
    private BigDecimal consumptionTaxAmount;
    private BigDecimal totalTax;
    private LocalDate calculationDate;
    private UUID rcepRuleId;
    private LocalDateTime createdAt;

    public static TaxCalculationResponse from(TaxCalculationRecord record) {
        return TaxCalculationResponse.builder()
                .id(record.getId())
                .goodsId(record.getDeclarationGoodsId())
                .hsCode(record.getHsCode())
                .originCountry(record.getOriginCountry())
                .destinationCountry(record.getDestinationCountry())
                .goodsValue(record.getGoodsValue())
                .goodsCurrency(record.getGoodsCurrency())
                .exchangeRate(record.getExchangeRate())
                .goodsValueCny(record.getGoodsValueCny())
                .mfnDutyRate(record.getMfnDutyRate())
                .rcepApplicable(Boolean.TRUE.equals(record.getRcepApplicable()))
                .appliedDutyRate(record.getAppliedDutyRate())
                .dutyAmount(record.getDutyAmount())
                .vatRate(record.getVatRate())
                .vatAmount(record.getVatAmount())
                .consumptionTaxRate(record.getConsumptionTaxRate())
                .consumptionTaxAmount(record.getConsumptionTaxAmount())
                .totalTax(record.getTotalTax())
                .calculationDate(record.getCalculationDate())
                .rcepRuleId(record.getRcepRuleId())
                .createdAt(record.getCreatedAt())
                .build();
    }
}
