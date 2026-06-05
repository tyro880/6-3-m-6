package com.customs.domain.warehouse.repository;

import com.customs.domain.warehouse.entity.OutboundOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OutboundOrderRepository extends JpaRepository<OutboundOrder, UUID> {

    Optional<OutboundOrder> findByOutboundNo(String outboundNo);

    @Query("SELECT o FROM OutboundOrder o LEFT JOIN FETCH o.lines WHERE o.id = :id")
    Optional<OutboundOrder> findByIdWithLines(UUID id);

    Optional<OutboundOrder> findByDeclarationId(UUID declarationId);
}
