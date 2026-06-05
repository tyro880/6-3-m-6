package com.customs.infrastructure.messaging;

import com.customs.application.blockchain.BlockchainEvidenceService;
import com.customs.common.enums.EvidenceEventType;
import com.customs.common.util.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class BlockchainEvidenceEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(BlockchainEvidenceEventConsumer.class);

    private final BlockchainEvidenceService blockchainEvidenceService;

    public BlockchainEvidenceEventConsumer(BlockchainEvidenceService blockchainEvidenceService) {
        this.blockchainEvidenceService = blockchainEvidenceService;
    }

    @RabbitListener(queues = RabbitMQConfig.BLOCKCHAIN_EVIDENCE_QUEUE)
    public void handleBlockchainEvidenceEvent(Map<String, String> message) {
        String declarationId = message.get("declarationId");
        String eventType = message.get("eventType");
        String tenantId = message.get("tenantId");

        log.info("Received blockchain evidence event: declaration={}, event={}, tenant={}",
                declarationId, eventType, tenantId);

        try {
            TenantContext.setTenantId(tenantId);
            blockchainEvidenceService.storeEvidence(
                    UUID.fromString(declarationId),
                    EvidenceEventType.valueOf(eventType));
        } catch (Exception e) {
            log.error("Failed to process blockchain evidence event: declaration={}, event={}",
                    declarationId, eventType, e);
        } finally {
            TenantContext.clear();
        }
    }
}
