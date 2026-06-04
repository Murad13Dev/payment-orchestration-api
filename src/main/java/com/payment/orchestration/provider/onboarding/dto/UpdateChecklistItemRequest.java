package com.payment.orchestration.provider.onboarding.dto;

import com.payment.orchestration.provider.onboarding.enums.ProviderChecklistStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateChecklistItemRequest(
        @NotNull ProviderChecklistStatus status,
        String notes
) {}
