package com.customs.infrastructure.audit;

import com.customs.common.util.TenantContext;
import com.customs.domain.audit.entity.AuditLog;
import com.customs.domain.audit.repository.AuditLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditService(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    public void logChange(String entityType, UUID entityId, String action,
                          Map<String, Object> changeSet) {
        UUID userId = getCurrentUserId();
        String userName = getCurrentUserName();

        AuditLog auditLog = AuditLog.builder()
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .changeSet(changeSet)
                .userId(userId)
                .userName(userName)
                .build();

        auditLogRepository.save(auditLog);
    }

    public void logStateChange(String entityType, UUID entityId,
                               String oldState, String newState) {
        logChange(entityType, entityId, "STATE_CHANGE",
                Map.of("oldState", oldState, "newState", newState));
    }

    public void logCreate(String entityType, UUID entityId) {
        logChange(entityType, entityId, "CREATE", Map.of());
    }

    public void logDelete(String entityType, UUID entityId) {
        logChange(entityType, entityId, "DELETE", Map.of());
    }

    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof String userId) {
            try {
                return UUID.fromString(userId);
            } catch (IllegalArgumentException e) {
                // fallback
            }
        }
        return UUID.fromString("00000000-0000-0000-0000-000000000000");
    }

    private String getCurrentUserName() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof Map<?, ?> details) {
            Object username = details.get("username");
            if (username != null) return username.toString();
        }
        return "system";
    }
}
