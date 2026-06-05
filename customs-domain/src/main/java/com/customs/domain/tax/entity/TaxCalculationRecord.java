package com.customs.domain.tax.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tax_calculation_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class TaxCalculationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "declaration_goods_id")
    private UUID declarationGoodsId;

    @Column(name = "hs_code", length = 13, nullable = false)
    private String hsCode;

    @Column(name = "origin_country", length = 3, nullable = false)
    private String originCountry;

    @Column(name = "destination_country", length = 3, nullable = false)
    @Builder.Default
    private String destinationCountry = "CN";

    @Column(name = "goods_value", precision = 18, scale = 4, nullable = false)
    private BigDecimal goodsValue;

    @Column(name = "goods_currency", length = 3, nullable = false)
    private String goodsCurrency;

    @Column(name = "exchange_rate", precision = 12, scale = 6, nullable = false)
    private BigDecimal exchangeRate;

    @Column(name = "goods_value_cny", precision = 18, scale = 4, nullable = false)
    private BigDecimal goodsValueCny;

    @Column(name = "mfn_duty_rate", precision = 8, scale = 4)
    private BigDecimal mfnDutyRate;

    @Column(name = "rcep_applicable")
    @Builder.Default
    private Boolean rcepApplicable = false;

    @Column(name = "applied_duty_rate", precision = 8, scale = 4, nullable = false)
    private BigDecimal appliedDutyRate;

    @Column(name = "duty_amount", precision = 18, scale = 4, nullable = false)
    private BigDecimal dutyAmount;

    @Column(name = "vat_rate", precision = 8, scale = 4, nullable = false)
    @Builder.Default
    private BigDecimal vatRate = new BigDecimal("0.13");

    @Column(name = "vat_amount", precision = 18, scale = 4, nullable = false)
    private BigDecimal vatAmount;

    @Column(name = "consumption_tax_rate", precision = 8, scale = 4)
    @Builder.Default
    private BigDecimal consumptionTaxRate = BigDecimal.ZERO;

    @Column(name = "consumption_tax_amount", precision = 18, scale = 4)
    @Builder.Default
    private BigDecimal consumptionTaxAmount = BigDecimal.ZERO;

    @Column(name = "total_tax", precision = 18, scale = 4, nullable = false)
    private BigDecimal totalTax;

    @Column(name = "calculation_date", nullable = false)
    private LocalDate calculationDate;

    @Column(name = "rcep_rule_id")
    private UUID rcepRuleId;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
