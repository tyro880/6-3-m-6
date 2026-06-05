package com.customs.application.warehouse;

import com.customs.common.exception.BusinessException;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.entity.DeclarationGoods;
import com.customs.domain.declaration.repository.DeclarationRepository;
import com.customs.domain.warehouse.entity.OutboundOrder;
import com.customs.domain.warehouse.entity.OutboundOrderLine;
import com.customs.domain.warehouse.repository.OutboundOrderRepository;
import com.customs.infrastructure.elasticsearch.DeclarationIndexService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class WarehouseApplicationService {

    private final OutboundOrderRepository outboundOrderRepository;
    private final DeclarationRepository declarationRepository;
    private final DeclarationIndexService indexService;

    public WarehouseApplicationService(OutboundOrderRepository outboundOrderRepository,
                                        DeclarationRepository declarationRepository,
                                        DeclarationIndexService indexService) {
        this.outboundOrderRepository = outboundOrderRepository;
        this.declarationRepository = declarationRepository;
        this.indexService = indexService;
    }

    @Transactional
    public OutboundOrder createOutboundOrder(OutboundOrder order) {
        order.setStatus("PENDING");
        return outboundOrderRepository.save(order);
    }

    @Transactional
    public void linkToDeclaration(UUID outboundOrderId, UUID declarationId) {
        OutboundOrder order = outboundOrderRepository.findById(outboundOrderId)
                .orElseThrow(() -> new BusinessException("Outbound order not found"));
        declarationRepository.findById(declarationId)
                .orElseThrow(() -> new BusinessException("Declaration not found"));

        order.setDeclarationId(declarationId);
        outboundOrderRepository.save(order);
    }

    @Transactional
    public Declaration populateGoodsFromOutbound(UUID outboundOrderId, UUID declarationId) {
        OutboundOrder outbound = outboundOrderRepository.findByIdWithLines(outboundOrderId)
                .orElseThrow(() -> new BusinessException("Outbound order not found"));

        Declaration declaration = declarationRepository.findByIdWithGoods(declarationId)
                .orElseThrow(() -> new BusinessException("Declaration not found"));

        int startNo = declaration.getGoodsList().size() + 1;
        AtomicInteger seq = new AtomicInteger(startNo);
        BigDecimal totalWeight = declaration.getTotalWeightGross() != null
                ? declaration.getTotalWeightGross() : BigDecimal.ZERO;
        int totalPackages = declaration.getTotalPackages() != null
                ? declaration.getTotalPackages() : 0;

        for (OutboundOrderLine line : outbound.getLines()) {
            DeclarationGoods goods = DeclarationGoods.builder()
                    .goodsNo(seq.getAndIncrement())
                    .sku(line.getSku())
                    .itemName(line.getProductName() != null ? line.getProductName() : line.getSku())
                    .hsCode("0000000000")
                    .quantity(line.getQuantity())
                    .unit("007")
                    .unitPrice(BigDecimal.ZERO)
                    .totalPrice(BigDecimal.ZERO)
                    .weightGross(line.getWeightGross())
                    .weightNet(line.getWeightNet())
                    .outboundOrderId(outbound.getId())
                    .outboundLineId(line.getId())
                    .build();

            declaration.addGoods(goods);

            if (line.getWeightGross() != null) {
                totalWeight = totalWeight.add(line.getWeightGross());
            }
            if (line.getPackageQty() != null) {
                totalPackages += line.getPackageQty();
            }
        }

        declaration.setTotalWeightGross(totalWeight);
        declaration.setTotalPackages(totalPackages);

        outbound.setDeclarationId(declarationId);
        outbound.setStatus("LINKED");
        outboundOrderRepository.save(outbound);

        Declaration saved = declarationRepository.save(declaration);
        indexService.indexDeclaration(saved);
        return saved;
    }
}
