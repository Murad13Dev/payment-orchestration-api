package com.payment.orchestration.reconciliation.enums;

public enum MatchStatus {
    MATCHED,
    AMOUNT_MISMATCH,
    STATUS_MISMATCH,
    MISSING_INTERNAL,   // provider has it, we don't
    MISSING_PROVIDER    // we have it, provider doesn't
}
