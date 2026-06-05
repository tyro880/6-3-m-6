package com.customs.domain.finance.repository;

import com.customs.domain.finance.entity.DutyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DutyRecordRepository extends JpaRepository<DutyRecord, UUID> {

    Optional<DutyRecord> findByDeclarationId(UUID declarationId);

    @Query("SELECT dr FROM DutyRecord dr LEFT JOIN FETCH dr.allocations WHERE dr.declarationId = :declarationId")
    Optional<DutyRecord> findByDeclarationIdWithAllocations(UUID declarationId);
}
