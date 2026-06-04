package com.payment.orchestration.incident.dto;

import com.payment.orchestration.incident.enums.IncidentSeverity;
import com.payment.orchestration.incident.enums.IncidentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateIncidentRequest(
        @NotNull  IncidentType     incidentType,
        IncidentSeverity           severity,    // null = use IncidentType default
        @NotBlank @Size(max = 255)
        String                     title,
        String                     description
) {}
