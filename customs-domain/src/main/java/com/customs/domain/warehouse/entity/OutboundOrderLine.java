package com.customs.domain.warehouse.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "outbound_order_lines")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class OutboundOrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outbound_order_id", nullable = false)
    @ToString.Exclude
    private OutboundOrder outboundOrder;

    @Column(name = "line_no", nullable = false)
    private Integer lineNo;

    @Column(length = 100, nullable = false)
    private String sku;

    @Column(name = "product_name", length = 500)
    private String productName;

    @Column(precision = 14, scale = 4, nullable = false)
    private BigDecimal quantity;

    @Column(name = "weight_gross", precision = 14, scale = 4)
    private BigDecimal weightGross;

    @Column(name = "weight_net", precision = 14, scale = 4)
    private BigDecimal weightNet;

    @Column(name = "package_type", length = 10)
    private String packageType;

    @Column(name = "package_qty")
    private Integer packageQty;

    @Column(length = 100)
    private String dimensions;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
