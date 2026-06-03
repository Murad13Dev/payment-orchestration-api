package com.payment.orchestration.notification.enums;

public enum NotificationType {
    PROVIDER_DOWN,
    HIGH_DECLINE_RATE,
    WEBHOOK_DEAD_LETTER,
    SETTLEMENT_COMPLETED,
    RECONCILIATION_MISMATCH
}
