package com.payment.orchestration.consistency.enums;

public enum ConsistencyIssueType {
    PAYMENT_WITHOUT_LEDGER_ENTRY,
    REFUND_WITHOUT_LEDGER_ENTRY,
    PAYMENT_IN_MULTIPLE_SETTLEMENTS,
    NEGATIVE_BALANCE,
    OLD_UNSETTLED_PAYMENT
}
