package com.customs.domain.tax.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "rcep_rules")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class RcepRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "hs_code_prefix", length = 10, nullable = false)
    private String hsCodePrefix;

    @Column(name = "origin_country", length = 3, nullable = false)
    private String originCountry;

    @Column(name = "destination_country", length = 3, nullable = false)
    private String destinationCountry;

    @Column(name = "preferential_rate", precision = 8, scale = 4, nullable = false)
    private BigDecimal preferentialRate;

    @Column(name = "mfn_rate", precision = 8, scale = 4)
    private BigDecimal mfnRate;

    @Column(name = "rule_of_origin", length = 500)
    private String ruleOfOrigin;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "rcep_annex", length = 50)
    private String rcepAnnex;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public boolean isEffective(LocalDate date) {
        if (!Boolean.TRUE.equals(isActive)) return false;
        if (date.isBefore(effectiveDate)) return false;
        return expiryDate == null || !date.isAfter(expiryDate);
    }
}
