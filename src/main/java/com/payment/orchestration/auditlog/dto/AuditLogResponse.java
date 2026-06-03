package com.payment.orchestration.auditlog.dto;

import com.payment.orchestration.auditlog.entity.AuditLog;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class AuditLogResponse {

    private Long            id;
    private UUID            actorId;
    private String          actorEmail;
    private AuditEntityType entityType;
    private String          entityId;
    private AuditAction     action;
    private String          description;
    private String          changes;
    private String          ipAddress;
    private LocalDateTime   createdAt;

    public static AuditLogResponse from(AuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .actorId(log.getActorId())
                .actorEmail(log.getActorEmail())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .action(log.getAction())
                .description(log.getDescription())
                .changes(log.getChanges())
                .ipAddress(log.getIpAddress())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
