package com.customs.infrastructure.tax.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxRateInfo {

    private String hsCode;
    private BigDecimal mfnRate;
    private BigDecimal generalRate;
    private BigDecimal vatRate;
    private BigDecimal consumptionTaxRate;

    public String toCacheString() {
        return hsCode + "|" + mfnRate.toPlainString() + "|" +
                generalRate.toPlainString() + "|" + vatRate.toPlainString() + "|" +
                consumptionTaxRate.toPlainString();
    }

    public static TaxRateInfo fromCacheString(String cached) {
        String[] parts = cached.split("\\|");
        return TaxRateInfo.builder()
                .hsCode(parts[0])
                .mfnRate(new BigDecimal(parts[1]))
                .generalRate(new BigDecimal(parts[2]))
                .vatRate(new BigDecimal(parts[3]))
                .consumptionTaxRate(new BigDecimal(parts[4]))
                .build();
    }
}
