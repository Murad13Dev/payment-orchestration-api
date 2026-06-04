package com.payment.orchestration.incident.runbook;

import com.payment.orchestration.incident.enums.IncidentSeverity;

import java.util.List;

public record RunbookEntry(
        String             id,
        String             title,
        IncidentSeverity   severity,
        String             detectionCriteria,
        List<String>       immediateActions,
        List<String>       resolutionSteps,
        String             escalation,
        String             communicationTemplate,
        String             rollbackProcedure
) {}
