package com.customs.domain.finance.entity;

import com.customs.common.enums.DutyAllocationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "duty_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class DutyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "declaration_id", nullable = false)
    private UUID declarationId;

    @Column(name = "total_duty", precision = 18, scale = 4)
    private BigDecimal totalDuty;

    @Column(name = "total_tax", precision = 18, scale = 4)
    private BigDecimal totalTax;

    @Enumerated(EnumType.STRING)
    @Column(name = "allocation_type", length = 20)
    private DutyAllocationType allocationType;

    @Column(nullable = false)
    private Boolean allocated;

    @Column(name = "payment_status", length = 20)
    private String paymentStatus;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "dutyRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DutyAllocation> allocations = new ArrayList<>();
}
