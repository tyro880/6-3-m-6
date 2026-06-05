package com.customs.domain.declaration.entity;

import com.customs.common.enums.DeclarationState;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "declarations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Declaration {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "declaration_no", unique = true, nullable = false)
    private String declarationNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeclarationState status;

    @Column(name = "purchase_order_id")
    private UUID purchaseOrderId;

    @Column(name = "customs_code", length = 10)
    private String customsCode;

    @Column(name = "port_code", length = 10)
    private String portCode;

    @Column(name = "ie_flag", length = 1)
    private String ieFlag;

    @Column(name = "trade_mode", length = 10)
    private String tradeMode;

    @Column(name = "transport_mode", length = 5)
    private String transportMode;

    @Column(name = "shipper_name")
    private String shipperName;

    @Column(name = "consignee_name")
    private String consigneeName;

    @Column(name = "consignee_code", length = 50)
    private String consigneeCode;

    @Column(name = "agent_code", length = 50)
    private String agentCode;

    @Column(name = "agent_name")
    private String agentName;

    @Column(name = "declare_date")
    private LocalDate declareDate;

    @Column(name = "total_value", precision = 18, scale = 4)
    private BigDecimal totalValue;

    @Column(length = 3)
    private String currency;

    @Column(name = "total_duty", precision = 18, scale = 4)
    private BigDecimal totalDuty;

    @Column(name = "total_tax", precision = 18, scale = 4)
    private BigDecimal totalTax;

    @Column(name = "total_weight_gross", precision = 14, scale = 4)
    private BigDecimal totalWeightGross;

    @Column(name = "total_weight_net", precision = 14, scale = 4)
    private BigDecimal totalWeightNet;

    @Column(name = "total_packages")
    private Integer totalPackages;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

    @Column(name = "customs_response_id", length = 100)
    private String customsResponseId;

    @Version
    private Integer version;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "declaration", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("goodsNo ASC")
    @Builder.Default
    private List<DeclarationGoods> goodsList = new ArrayList<>();

    @OneToMany(mappedBy = "declaration", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DeclarationDocument> documents = new ArrayList<>();

    public void addGoods(DeclarationGoods goods) {
        goodsList.add(goods);
        goods.setDeclaration(this);
    }

    public void removeGoods(DeclarationGoods goods) {
        goodsList.remove(goods);
        goods.setDeclaration(null);
    }
}
