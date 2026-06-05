package com.customs.domain.warehouse.entity;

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
@Table(name = "outbound_orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class OutboundOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "outbound_no", unique = true, nullable = false, length = 50)
    private String outboundNo;

    @Column(name = "warehouse_code", length = 20)
    private String warehouseCode;

    @Column(name = "declaration_id")
    private UUID declarationId;

    @Column(length = 20)
    private String status;

    @Column(name = "total_weight", precision = 14, scale = 4)
    private BigDecimal totalWeight;

    @Column(name = "total_packages")
    private Integer totalPackages;

    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "outboundOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lineNo ASC")
    @Builder.Default
    private List<OutboundOrderLine> lines = new ArrayList<>();

    public void addLine(OutboundOrderLine line) {
        lines.add(line);
        line.setOutboundOrder(this);
    }
}
