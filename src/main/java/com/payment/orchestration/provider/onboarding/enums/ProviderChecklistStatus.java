package com.payment.orchestration.provider.onboarding.enums;

public enum ProviderChecklistStatus {
    NOT_CHECKED,
    PASSED,
    FAILED,
    NA          // not applicable for this provider (e.g. no webhook support)
}
