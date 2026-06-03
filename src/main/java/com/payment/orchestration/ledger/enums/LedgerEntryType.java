package com.payment.orchestration.ledger.enums;

public enum LedgerEntryType {
    PAYMENT_SUCCEEDED,
    FEE_CHARGED,
    REFUND_ISSUED,
    REFUND_FEE_REVERSED,
    WITHDRAWAL_PROCESSED,
    WITHDRAWAL_FEE_CHARGED,
    SETTLEMENT_PAID,
    ADJUSTMENT
}
