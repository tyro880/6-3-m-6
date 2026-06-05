package com.customs.domain.purchaseorder.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "purchase_order_lines")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class PurchaseOrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    @ToString.Exclude
    private PurchaseOrder purchaseOrder;

    @Column(name = "line_no", nullable = false)
    private Integer lineNo;

    @Column(length = 100)
    private String sku;

    @Column(name = "product_name", length = 500, nullable = false)
    private String productName;

    @Column(name = "hs_code", length = 13)
    private String hsCode;

    @Column(precision = 14, scale = 4, nullable = false)
    private BigDecimal quantity;

    @Column(length = 10)
    private String unit;

    @Column(name = "unit_price", precision = 18, scale = 6, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "total_price", precision = 18, scale = 4, nullable = false)
    private BigDecimal totalPrice;

    @Column(name = "origin_country", length = 3)
    private String originCountry;

    @Column(name = "weight_per_unit", precision = 10, scale = 4)
    private BigDecimal weightPerUnit;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
