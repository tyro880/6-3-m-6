package com.customs.application.statemachine;

import com.customs.common.enums.DeclarationEvent;
import com.customs.common.enums.DeclarationState;
import com.customs.common.enums.EvidenceEventType;
import com.customs.common.exception.DeclarationStateException;
import com.customs.domain.declaration.entity.Declaration;
import com.customs.domain.declaration.repository.DeclarationRepository;
import com.customs.infrastructure.audit.AuditService;
import com.customs.infrastructure.elasticsearch.DeclarationIndexService;
import com.customs.infrastructure.messaging.DeclarationEventProducer;
import com.customs.common.util.TenantContext;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
public class DeclarationStateMachineService {

    private static final Set<DeclarationState> BLOCKCHAIN_STATES = Set.of(
            DeclarationState.SUBMITTED, DeclarationState.ACCEPTED,
            DeclarationState.RELEASED, DeclarationState.COMPLETED);

    private final StateMachineFactory<DeclarationState, DeclarationEvent> factory;
    private final DeclarationRepository declarationRepository;
    private final AuditService auditService;
    private final DeclarationEventProducer eventProducer;
    private final DeclarationIndexService indexService;

    public DeclarationStateMachineService(
            StateMachineFactory<DeclarationState, DeclarationEvent> factory,
            DeclarationRepository declarationRepository,
            AuditService auditService,
            DeclarationEventProducer eventProducer,
            DeclarationIndexService indexService) {
        this.factory = factory;
        this.declarationRepository = declarationRepository;
        this.auditService = auditService;
        this.eventProducer = eventProducer;
        this.indexService = indexService;
    }

    @Transactional
    public boolean sendEvent(UUID declarationId, DeclarationEvent event) {
        Declaration declaration = declarationRepository.findById(declarationId)
                .orElseThrow(() -> new DeclarationStateException("Declaration not found: " + declarationId));

        DeclarationState oldState = declaration.getStatus();
        StateMachine<DeclarationState, DeclarationEvent> sm = buildStateMachine(declaration);

        Message<DeclarationEvent> message = MessageBuilder.withPayload(event)
                .setHeader("declaration_id", declarationId)
                .build();

        var result = sm.sendEvent(Mono.just(message)).blockLast();
        boolean accepted = result != null && result.getResultType() ==
                org.springframework.statemachine.StateMachineEventResult.ResultType.ACCEPTED;

        if (accepted) {
            DeclarationState newState = sm.getState().getId();
            declaration.setStatus(newState);
            updateTimestamps(declaration, newState);
            declarationRepository.save(declaration);

            auditService.logStateChange("Declaration", declarationId,
                    oldState.name(), newState.name());
            eventProducer.publishStatusChange(declarationId, newState.name(),
                    TenantContext.getTenantId());
            indexService.indexDeclaration(declaration);

            if (BLOCKCHAIN_STATES.contains(newState)) {
                eventProducer.publishBlockchainEvidenceEvent(declarationId,
                        mapStateToEventType(newState).name(), TenantContext.getTenantId());
            }
        }

        return accepted;
    }

    public boolean canTransition(UUID declarationId, DeclarationEvent event) {
        Declaration declaration = declarationRepository.findById(declarationId).orElse(null);
        if (declaration == null) return false;

        StateMachine<DeclarationState, DeclarationEvent> sm = buildStateMachine(declaration);
        return sm.getTransitions().stream()
                .anyMatch(t -> t.getSource().getId() == declaration.getStatus()
                        && t.getTrigger().getEvent() == event);
    }

    private StateMachine<DeclarationState, DeclarationEvent> buildStateMachine(Declaration declaration) {
        StateMachine<DeclarationState, DeclarationEvent> sm = factory.getStateMachine(declaration.getId().toString());
        sm.stopReactively().block();
        sm.getStateMachineAccessor().doWithAllRegions(accessor ->
                accessor.resetStateMachineReactively(
                        new DefaultStateMachineContext<>(declaration.getStatus(), null, null, null)
                ).block()
        );
        sm.startReactively().block();
        return sm;
    }

    private void updateTimestamps(Declaration declaration, DeclarationState newState) {
        switch (newState) {
            case SUBMITTED -> declaration.setSubmittedAt(LocalDateTime.now());
            case ACCEPTED -> declaration.setAcceptedAt(LocalDateTime.now());
            case RELEASED -> declaration.setReleasedAt(LocalDateTime.now());
            default -> {}
        }
    }

    private EvidenceEventType mapStateToEventType(DeclarationState state) {
        return switch (state) {
            case SUBMITTED -> EvidenceEventType.SUBMIT;
            case ACCEPTED -> EvidenceEventType.ACCEPT;
            case RELEASED -> EvidenceEventType.RELEASE;
            case COMPLETED -> EvidenceEventType.COMPLETE;
            default -> null;
        };
    }
}
