package com.customs.domain.declaration.repository;

import com.customs.domain.declaration.entity.DeclarationGoods;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeclarationGoodsRepository extends JpaRepository<DeclarationGoods, UUID> {

    List<DeclarationGoods> findByDeclarationIdOrderByGoodsNo(UUID declarationId);

    void deleteByDeclarationId(UUID declarationId);
}
