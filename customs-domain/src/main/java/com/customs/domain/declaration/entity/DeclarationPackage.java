package com.customs.domain.declaration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "declaration_packages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class DeclarationPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "declaration_id", nullable = false)
    @ToString.Exclude
    private Declaration declaration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goods_id")
    @ToString.Exclude
    private DeclarationGoods goods;

    @Column(name = "package_no", nullable = false)
    private Integer packageNo;

    @Column(name = "package_type", length = 10)
    private String packageType;

    private Integer quantity;

    @Column(precision = 14, scale = 4)
    private BigDecimal weight;

    @Column(length = 100)
    private String dimensions;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
