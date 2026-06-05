package com.customs.domain.declaration.repository;

import com.customs.common.enums.DeclarationState;
import com.customs.domain.declaration.entity.Declaration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeclarationRepository extends JpaRepository<Declaration, UUID> {

    Optional<Declaration> findByDeclarationNo(String declarationNo);

    Page<Declaration> findByStatus(DeclarationState status, Pageable pageable);

    @Query("SELECT d FROM Declaration d LEFT JOIN FETCH d.goodsList WHERE d.id = :id")
    Optional<Declaration> findByIdWithGoods(UUID id);

    @Query("SELECT d FROM Declaration d LEFT JOIN FETCH d.goodsList LEFT JOIN FETCH d.documents WHERE d.id = :id")
    Optional<Declaration> findByIdFull(UUID id);

    boolean existsByDeclarationNo(String declarationNo);

    Page<Declaration> findByPurchaseOrderId(UUID purchaseOrderId, Pageable pageable);
}
