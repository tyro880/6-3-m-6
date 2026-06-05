package com.customs.infrastructure.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class DeclarationEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public DeclarationEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishSubmitEvent(UUID declarationId, String tenantId) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DECLARATION_EXCHANGE,
                "declaration.submit.new",
                Map.of("declarationId", declarationId.toString(), "tenantId", tenantId)
        );
    }

    public void publishStatusChange(UUID declarationId, String status, String tenantId) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DECLARATION_EXCHANGE,
                "declaration.status.changed",
                Map.of("declarationId", declarationId.toString(), "status", status, "tenantId", tenantId)
        );
    }

    public void publishIndexEvent(UUID declarationId, String tenantId) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DECLARATION_EXCHANGE,
                "declaration.index.update",
                Map.of("declarationId", declarationId.toString(), "tenantId", tenantId)
        );
    }

    public void publishBlockchainEvidenceEvent(UUID declarationId, String eventType, String tenantId) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DECLARATION_EXCHANGE,
                "declaration.blockchain.store",
                Map.of("declarationId", declarationId.toString(),
                        "eventType", eventType,
                        "tenantId", tenantId)
        );
    }
}
