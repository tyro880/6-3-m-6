package com.customs.domain.blockchain.repository;

import com.customs.common.enums.BlockchainEvidenceStatus;
import com.customs.common.enums.EvidenceEventType;
import com.customs.domain.blockchain.entity.BlockchainEvidence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BlockchainEvidenceRepository extends JpaRepository<BlockchainEvidence, UUID> {

    List<BlockchainEvidence> findByDeclarationIdOrderByCreatedAtAsc(UUID declarationId);

    List<BlockchainEvidence> findByStatus(BlockchainEvidenceStatus status);

    Optional<BlockchainEvidence> findByDeclarationIdAndEventType(UUID declarationId, EvidenceEventType eventType);

    boolean existsByDeclarationIdAndEventType(UUID declarationId, EvidenceEventType eventType);
}
