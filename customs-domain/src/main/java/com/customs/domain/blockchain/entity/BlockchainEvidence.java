package com.customs.domain.blockchain.entity;

import com.customs.common.enums.BlockchainEvidenceStatus;
import com.customs.common.enums.EvidenceEventType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "blockchain_evidences")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class BlockchainEvidence {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "declaration_id", nullable = false)
    private UUID declarationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EvidenceEventType eventType;

    @Column(name = "data_hash", length = 66, nullable = false)
    private String dataHash;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_data_snapshot", columnDefinition = "jsonb")
    private String rawDataSnapshot;

    @Column(name = "tx_hash", length = 66)
    private String txHash;

    @Column(name = "block_number")
    private Long blockNumber;

    @Column(name = "chain_timestamp")
    private LocalDateTime chainTimestamp;

    @Column(name = "contract_address", length = 42)
    private String contractAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private BlockchainEvidenceStatus status = BlockchainEvidenceStatus.PENDING;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "error_message")
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;
}
