package com.payment.orchestration.provider.onboarding.dto;

import com.payment.orchestration.provider.onboarding.entity.ProviderChecklist;
import com.payment.orchestration.provider.onboarding.enums.ProviderChecklistItem;
import com.payment.orchestration.provider.onboarding.enums.ProviderChecklistStatus;

import java.time.LocalDateTime;

public record ChecklistItemResponse(
        ProviderChecklistItem   item,
        String                  description,
        boolean                 required,
        ProviderChecklistStatus status,
        String                  notes,
        String                  checkedBy,
        LocalDateTime           checkedAt
) {
    public static ChecklistItemResponse from(ProviderChecklist c) {
        return new ChecklistItemResponse(
                c.getChecklistItem(),
                c.getChecklistItem().getDescription(),
                c.getChecklistItem().isRequired(),
                c.getStatus(),
                c.getNotes(),
                c.getCheckedBy(),
                c.getCheckedAt()
        );
    }
}
