package com.customs.domain.tax.repository;

import com.customs.domain.tax.entity.TaxCalculationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaxCalculationRecordRepository extends JpaRepository<TaxCalculationRecord, UUID> {

    Optional<TaxCalculationRecord> findTopByDeclarationGoodsIdOrderByCreatedAtDesc(UUID declarationGoodsId);

    List<TaxCalculationRecord> findByDeclarationGoodsIdIn(List<UUID> goodsIds);
}
