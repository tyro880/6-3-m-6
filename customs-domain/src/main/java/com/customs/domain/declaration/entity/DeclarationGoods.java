package com.customs.domain.declaration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "declaration_goods")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class DeclarationGoods {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "declaration_id", nullable = false)
    @ToString.Exclude
    private Declaration declaration;

    @Column(name = "goods_no", nullable = false)
    private Integer goodsNo;

    @Column(length = 100)
    private String sku;

    @Column(name = "item_name", length = 500, nullable = false)
    private String itemName;

    @Column(name = "item_name_en", length = 500)
    private String itemNameEn;

    @Column(name = "hs_code", length = 13, nullable = false)
    private String hsCode;

    @Column(length = 500)
    private String specification;

    @Column(precision = 14, scale = 4, nullable = false)
    private BigDecimal quantity;

    @Column(length = 10, nullable = false)
    private String unit;

    @Column(name = "unit_price", precision = 18, scale = 6, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "total_price", precision = 18, scale = 4, nullable = false)
    private BigDecimal totalPrice;

    @Column(length = 3)
    private String currency;

    @Column(name = "origin_country", length = 3)
    private String originCountry;

    @Column(name = "duty_rate", precision = 8, scale = 4)
    private BigDecimal dutyRate;

    @Column(name = "duty_amount", precision = 18, scale = 4)
    private BigDecimal dutyAmount;

    @Column(name = "tax_rate", precision = 8, scale = 4)
    private BigDecimal taxRate;

    @Column(name = "tax_amount", precision = 18, scale = 4)
    private BigDecimal taxAmount;

    @Column(name = "weight_gross", precision = 14, scale = 4)
    private BigDecimal weightGross;

    @Column(name = "weight_net", precision = 14, scale = 4)
    private BigDecimal weightNet;

    @Column(name = "outbound_order_id")
    private UUID outboundOrderId;

    @Column(name = "outbound_line_id")
    private UUID outboundLineId;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "goods", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DeclarationPackage> packages = new ArrayList<>();
}
