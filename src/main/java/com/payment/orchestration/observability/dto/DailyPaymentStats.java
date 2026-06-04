package com.payment.orchestration.observability.dto;

public record DailyPaymentStats(
        String date,       // "2026-06-04"
        long   total,
        long   succeeded,
        long   failed
) {}
