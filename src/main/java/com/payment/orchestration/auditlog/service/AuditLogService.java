package com.payment.orchestration.auditlog.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.orchestration.auditlog.entity.AuditLog;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.repository.AuditLogRepository;
import com.payment.orchestration.common.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final SecurityUtils      securityUtils;
    private final ObjectMapper       objectMapper;

    public void log(AuditEntityType entityType, UUID entityId,
                    AuditAction action, String description) {
        try {
            var principal = securityUtils.getCurrentPrincipal();
            persist(principal.getId(), principal.getEmail(),
                    entityType, entityId.toString(), action, description, null);
        } catch (Exception e) {
            log.warn("Audit log skipped (no principal or persist error): {}/{}", entityType, action);
        }
    }

    public void log(AuditEntityType entityType, UUID entityId,
                    AuditAction action, String description, Object changes) {
        try {
            var principal = securityUtils.getCurrentPrincipal();
            persist(principal.getId(), principal.getEmail(),
                    entityType, entityId.toString(), action, description, serialize(changes));
        } catch (Exception e) {
            log.warn("Audit log skipped: {}/{}", entityType, action);
        }
    }

    public void log(UUID actorId, String actorEmail,
                    AuditEntityType entityType, UUID entityId,
                    AuditAction action, String description) {
        persist(actorId, actorEmail, entityType, entityId.toString(), action, description, null);
    }

    // REQUIRES_NEW: runs in its own transaction so failures here never roll back the caller
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void persist(UUID actorId, String actorEmail,
                        AuditEntityType entityType, String entityId,
                        AuditAction action, String description, String changes) {
        try {
            auditLogRepository.save(AuditLog.builder()
                    .actorId(actorId)
                    .actorEmail(actorEmail)
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .description(description)
                    .changes(changes)
                    .build());
        } catch (Exception e) {
            log.error("Failed to save audit log: entityType={}, entityId={}, action={}",
                    entityType, entityId, action, e);
        }
    }

    private String serialize(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }
}
