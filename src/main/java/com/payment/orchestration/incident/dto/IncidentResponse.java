package com.payment.orchestration.incident.dto;

import com.payment.orchestration.incident.entity.Incident;
import com.payment.orchestration.incident.enums.IncidentSeverity;
import com.payment.orchestration.incident.enums.IncidentStatus;
import com.payment.orchestration.incident.enums.IncidentType;

import java.time.LocalDateTime;
import java.util.UUID;

public record IncidentResponse(
        UUID             id,
        IncidentType     incidentType,
        IncidentSeverity severity,
        String           severityDescription,
        String           title,
        String           description,
        IncidentStatus   status,
        String           runbookId,
        String           createdByEmail,
        LocalDateTime    acknowledgedAt,
        String           acknowledgedBy,
        LocalDateTime    resolvedAt,
        String           resolvedBy,
        String           resolutionNotes,
        LocalDateTime    createdAt,
        LocalDateTime    updatedAt
) {
    public static IncidentResponse from(Incident i) {
        return new IncidentResponse(
                i.getId(), i.getIncidentType(), i.getSeverity(),
                i.getSeverity().getDescription(),
                i.getTitle(), i.getDescription(), i.getStatus(),
                i.getRunbookId(), i.getCreatedByEmail(),
                i.getAcknowledgedAt(), i.getAcknowledgedBy(),
                i.getResolvedAt(), i.getResolvedBy(), i.getResolutionNotes(),
                i.getCreatedAt(), i.getUpdatedAt()
        );
    }
}
