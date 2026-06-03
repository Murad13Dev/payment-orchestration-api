package com.payment.orchestration.risk.enums;

/**
 * Severity ordering: ALLOW < REVIEW < REQUIRE_3DS < BLOCK
 * Higher ordinal = more restrictive.
 */
public enum RiskDecision {
    ALLOW,
    REVIEW,
    REQUIRE_3DS,
    BLOCK;

    public RiskDecision max(RiskDecision other) {
        return this.ordinal() >= other.ordinal() ? this : other;
    }
}
