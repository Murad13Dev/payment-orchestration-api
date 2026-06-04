package com.payment.orchestration.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResolveIncidentRequest(
        @NotBlank @Size(min = 10, max = 1000)
        String resolutionNotes
) {}
