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
@Table(name = "rcep_origin_certificates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class RcepOriginCertificate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "declaration_goods_id")
    private UUID declarationGoodsId;

    @Column(name = "certificate_no", length = 50, nullable = false)
    private String certificateNo;

    @Column(name = "issuing_country", length = 3, nullable = false)
    private String issuingCountry;

    @Column(name = "issuing_authority", length = 200)
    private String issuingAuthority;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "exporter_name", length = 300)
    private String exporterName;

    @Column(name = "producer_name", length = 300)
    private String producerName;

    @Column(name = "hs_code", length = 13, nullable = false)
    private String hsCode;

    @Column(name = "origin_criterion", length = 20, nullable = false)
    private String originCriterion;

    @Column(name = "fob_value", precision = 18, scale = 4)
    private BigDecimal fobValue;

    @Column(name = "non_originating_value", precision = 18, scale = 4)
    private BigDecimal nonOriginatingValue;

    @Column(name = "rvc_percentage", precision = 8, scale = 4)
    private BigDecimal rvcPercentage;

    @Column(name = "rvc_method", length = 20)
    private String rvcMethod;

    @Column(name = "verification_status", length = 20, nullable = false)
    @Builder.Default
    private String verificationStatus = "PENDING";

    @Column(name = "verification_notes", columnDefinition = "TEXT")
    private String verificationNotes;

    @Column(name = "verified_by")
    private UUID verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
