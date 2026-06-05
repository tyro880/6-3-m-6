package com.customs.domain.finance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "duty_allocations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class DutyAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "duty_record_id", nullable = false)
    @ToString.Exclude
    private DutyRecord dutyRecord;

    @Column(name = "goods_id", nullable = false)
    private UUID goodsId;

    @Column(name = "allocated_duty", precision = 18, scale = 4)
    private BigDecimal allocatedDuty;

    @Column(name = "allocated_tax", precision = 18, scale = 4)
    private BigDecimal allocatedTax;

    @Column(name = "allocation_ratio", precision = 8, scale = 6)
    private BigDecimal allocationRatio;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
