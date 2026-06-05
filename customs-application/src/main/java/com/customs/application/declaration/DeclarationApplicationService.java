package com.customs.application.declaration;

import com.customs.common.enums.DeclarationEvent;
import com.customs.common.enums.DeclarationState;
import com.customs.common.exception.BusinessException;
import com.customs.common.util.TenantContext;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.entity.DeclarationGoods;
import com.customs.domain.declaration.repository.DeclarationRepository;
import com.customs.application.statemachine.DeclarationStateMachineService;
import com.customs.infrastructure.audit.AuditService;
import com.customs.infrastructure.customs.CEB311Generator;
import com.customs.infrastructure.customs.CebXmlSigner;
import com.customs.infrastructure.customs.SingleWindowClient;
import com.customs.infrastructure.elasticsearch.DeclarationIndexService;
import com.customs.infrastructure.messaging.DeclarationEventProducer;
import com.customs.common.constants.CebMessageType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeclarationApplicationService {

    private final DeclarationRepository declarationRepository;
    private final DeclarationStateMachineService stateMachineService;
    private final CEB311Generator ceb311Generator;
    private final CebXmlSigner xmlSigner;
    private final SingleWindowClient singleWindowClient;
    private final DeclarationIndexService indexService;
    private final DeclarationEventProducer eventProducer;
    private final AuditService auditService;

    private static final AtomicLong SEQUENCE = new AtomicLong(System.currentTimeMillis() % 100000);

    public DeclarationApplicationService(DeclarationRepository declarationRepository,
                                          DeclarationStateMachineService stateMachineService,
                                          CEB311Generator ceb311Generator,
                                          CebXmlSigner xmlSigner,
                                          SingleWindowClient singleWindowClient,
                                          DeclarationIndexService indexService,
                                          DeclarationEventProducer eventProducer,
                                          AuditService auditService) {
        this.declarationRepository = declarationRepository;
        this.stateMachineService = stateMachineService;
        this.ceb311Generator = ceb311Generator;
        this.xmlSigner = xmlSigner;
        this.singleWindowClient = singleWindowClient;
        this.indexService = indexService;
        this.eventProducer = eventProducer;
        this.auditService = auditService;
    }

    @Transactional
    public Declaration createDeclaration(Declaration declaration, UUID userId) {
        declaration.setDeclarationNo(generateDeclarationNo());
        declaration.setStatus(DeclarationState.DRAFT);
        declaration.setCreatedBy(userId);

        Declaration saved = declarationRepository.save(declaration);
        auditService.logCreate("Declaration", saved.getId());
        indexService.indexDeclaration(saved);
        return saved;
    }

    @Transactional
    public Declaration updateDeclaration(UUID id, Declaration updated) {
        Declaration existing = declarationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Declaration not found"));

        if (existing.getStatus() != DeclarationState.DRAFT) {
            throw new BusinessException("Only DRAFT declarations can be edited");
        }

        existing.setCustomsCode(updated.getCustomsCode());
        existing.setPortCode(updated.getPortCode());
        existing.setIeFlag(updated.getIeFlag());
        existing.setTradeMode(updated.getTradeMode());
        existing.setTransportMode(updated.getTransportMode());
        existing.setShipperName(updated.getShipperName());
        existing.setConsigneeName(updated.getConsigneeName());
        existing.setConsigneeCode(updated.getConsigneeCode());
        existing.setAgentCode(updated.getAgentCode());
        existing.setAgentName(updated.getAgentName());
        existing.setDeclareDate(updated.getDeclareDate());
        existing.setTotalValue(updated.getTotalValue());
        existing.setCurrency(updated.getCurrency());
        existing.setTotalWeightGross(updated.getTotalWeightGross());
        existing.setTotalWeightNet(updated.getTotalWeightNet());
        existing.setTotalPackages(updated.getTotalPackages());

        Declaration saved = declarationRepository.save(existing);
        indexService.indexDeclaration(saved);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitDeclaration(UUID declarationId) {
        Declaration declaration = declarationRepository.findByIdFull(declarationId)
                .orElseThrow(() -> new BusinessException("Declaration not found"));

        validateForSubmission(declaration);

        if (declaration.getStatus() != DeclarationState.DRAFT
                && declaration.getStatus() != DeclarationState.REJECTED) {
            throw new BusinessException("Cannot submit declaration in current state: " + declaration.getStatus());
        }

        DeclarationState oldState = declaration.getStatus();
        declaration.setStatus(DeclarationState.SUBMITTED);
        declaration.setSubmittedAt(java.time.LocalDateTime.now());

        String xml = ceb311Generator.generate(declaration);
        String signedXml;
        try {
            signedXml = xmlSigner.signXml(xml);
        } catch (Exception e) {
            throw new BusinessException("XML signature failed: " + e.getMessage());
        }

        String responseId = singleWindowClient.submit(signedXml, CebMessageType.CEB311);
        declaration.setCustomsResponseId(responseId);

        declarationRepository.save(declaration);
        auditService.logStateChange("Declaration", declarationId, oldState.name(), DeclarationState.SUBMITTED.name());
        eventProducer.publishStatusChange(declarationId, DeclarationState.SUBMITTED.name(), TenantContext.getTenantId());
        indexService.indexDeclaration(declaration);
    }

    @Transactional
    public boolean processEvent(UUID declarationId, DeclarationEvent event) {
        return stateMachineService.sendEvent(declarationId, event);
    }

    public Declaration getDeclaration(UUID id) {
        return declarationRepository.findByIdFull(id)
                .orElseThrow(() -> new BusinessException("Declaration not found"));
    }

    public Page<Declaration> listDeclarations(Pageable pageable) {
        return declarationRepository.findAll(pageable);
    }

    @Transactional
    public void deleteDeclaration(UUID id) {
        Declaration declaration = declarationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Declaration not found"));

        if (declaration.getStatus() != DeclarationState.DRAFT) {
            throw new BusinessException("Only DRAFT declarations can be deleted");
        }

        declarationRepository.delete(declaration);
        indexService.deleteDeclaration(id.toString());
        auditService.logDelete("Declaration", id);
    }

    private void validateForSubmission(Declaration declaration) {
        if (declaration.getGoodsList() == null || declaration.getGoodsList().isEmpty()) {
            throw new BusinessException("Declaration must have at least one goods item");
        }
        if (declaration.getConsigneeCode() == null || declaration.getConsigneeCode().isBlank()) {
            throw new BusinessException("Consignee code is required");
        }
        if (declaration.getCustomsCode() == null || declaration.getCustomsCode().isBlank()) {
            throw new BusinessException("Customs code is required");
        }
    }

    private String generateDeclarationNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long seq = SEQUENCE.incrementAndGet();
        return "DEC" + date + String.format("%06d", seq % 1000000);
    }
}
