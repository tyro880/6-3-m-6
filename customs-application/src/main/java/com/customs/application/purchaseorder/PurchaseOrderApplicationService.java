package com.customs.application.purchaseorder;

import com.customs.common.enums.DeclarationState;
import com.customs.common.exception.BusinessException;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.entity.DeclarationGoods;
import com.customs.domain.declaration.repository.DeclarationRepository;
import com.customs.domain.purchaseorder.entity.PurchaseOrder;
import com.customs.domain.purchaseorder.entity.PurchaseOrderLine;
import com.customs.domain.purchaseorder.repository.PurchaseOrderRepository;
import com.customs.infrastructure.audit.AuditService;
import com.customs.infrastructure.elasticsearch.DeclarationIndexService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PurchaseOrderApplicationService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final DeclarationRepository declarationRepository;
    private final DeclarationIndexService indexService;
    private final AuditService auditService;

    private static final AtomicLong SEQ = new AtomicLong(System.currentTimeMillis() % 100000);

    public PurchaseOrderApplicationService(PurchaseOrderRepository purchaseOrderRepository,
                                            DeclarationRepository declarationRepository,
                                            DeclarationIndexService indexService,
                                            AuditService auditService) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.declarationRepository = declarationRepository;
        this.indexService = indexService;
        this.auditService = auditService;
    }

    @Transactional
    public PurchaseOrder createPurchaseOrder(PurchaseOrder po) {
        po.setStatus("PENDING");
        return purchaseOrderRepository.save(po);
    }

    public PurchaseOrder getPurchaseOrder(UUID id) {
        return purchaseOrderRepository.findByIdWithLines(id)
                .orElseThrow(() -> new BusinessException("Purchase order not found"));
    }

    public Page<PurchaseOrder> listPurchaseOrders(Pageable pageable) {
        return purchaseOrderRepository.findAll(pageable);
    }

    @Transactional
    public Declaration generateDeclaration(UUID purchaseOrderId, UUID userId) {
        PurchaseOrder po = purchaseOrderRepository.findByIdWithLines(purchaseOrderId)
                .orElseThrow(() -> new BusinessException("Purchase order not found"));

        Declaration declaration = Declaration.builder()
                .declarationNo(generateDeclarationNo())
                .status(DeclarationState.DRAFT)
                .purchaseOrderId(po.getId())
                .consigneeName(po.getSupplierName())
                .ieFlag("I")
                .currency(po.getCurrency())
                .totalValue(po.getTotalValue())
                .declareDate(LocalDate.now())
                .createdBy(userId)
                .goodsList(new ArrayList<>())
                .build();

        AtomicInteger seq = new AtomicInteger(1);
        BigDecimal totalWeight = BigDecimal.ZERO;

        for (PurchaseOrderLine line : po.getLines()) {
            DeclarationGoods goods = DeclarationGoods.builder()
                    .goodsNo(seq.getAndIncrement())
                    .sku(line.getSku())
                    .itemName(line.getProductName())
                    .hsCode(line.getHsCode() != null ? line.getHsCode() : "0000000000")
                    .quantity(line.getQuantity())
                    .unit(line.getUnit() != null ? line.getUnit() : "007")
                    .unitPrice(line.getUnitPrice())
                    .totalPrice(line.getTotalPrice())
                    .currency(po.getCurrency())
                    .originCountry(line.getOriginCountry() != null ? line.getOriginCountry() : po.getSupplierCountry())
                    .build();

            if (line.getWeightPerUnit() != null) {
                BigDecimal weight = line.getWeightPerUnit().multiply(line.getQuantity());
                goods.setWeightGross(weight);
                goods.setWeightNet(weight.multiply(new BigDecimal("0.95")));
                totalWeight = totalWeight.add(weight);
            }

            declaration.addGoods(goods);
        }

        declaration.setTotalWeightGross(totalWeight);
        declaration.setTotalPackages(po.getLines().size());

        Declaration saved = declarationRepository.save(declaration);
        po.setStatus("DECLARED");
        purchaseOrderRepository.save(po);

        auditService.logCreate("Declaration", saved.getId());
        indexService.indexDeclaration(saved);
        return saved;
    }

    @Transactional
    public List<Declaration> batchGenerateDeclarations(List<UUID> poIds, UUID userId) {
        List<Declaration> declarations = new ArrayList<>();
        for (UUID poId : poIds) {
            declarations.add(generateDeclaration(poId, userId));
        }
        return declarations;
    }

    private String generateDeclarationNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long seq = SEQ.incrementAndGet();
        return "DEC" + date + String.format("%06d", seq % 1000000);
    }
}
