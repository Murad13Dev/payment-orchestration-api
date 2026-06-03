package com.payment.orchestration.payment.enums;

public enum PaymentAttemptStatus {
    PENDING,
    PROCESSING,
    SUCCEEDED,
    FAILED,
    DECLINED,
    TIMEOUT,
    ERROR
}
