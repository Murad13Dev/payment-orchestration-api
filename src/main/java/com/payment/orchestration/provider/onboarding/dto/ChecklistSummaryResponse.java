package com.payment.orchestration.provider.onboarding.dto;

import java.util.List;
import java.util.UUID;

public record ChecklistSummaryResponse(
        UUID                       providerId,
        boolean                    readyForProduction,
        int                        totalItems,
        int                        passed,
        int                        failed,
        int                        notChecked,
        int                        na,
        List<String>               blockers,          // required items not yet PASSED
        List<ChecklistItemResponse> items
) {}
