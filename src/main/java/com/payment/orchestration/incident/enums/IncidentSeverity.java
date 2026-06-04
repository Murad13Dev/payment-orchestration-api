package com.payment.orchestration.incident.enums;

/**
 * Standardized severity levels for operational incidents.
 *
 * SEV1 — Real money flow stopped: all payment processing down, immediate all-hands response
 * SEV2 — Partial degradation: one provider unavailable or high fraud rate, urgent response
 * SEV3 — Delayed processing: webhooks/settlements delayed, response within business hours
 * SEV4 — Non-critical: admin UI issue, informational alert, can be handled next day
 */
public enum IncidentSeverity {

    SEV1("Real money flow stopped — immediate all-hands response required"),
    SEV2("Partial degradation — urgent response required"),
    SEV3("Delayed processing — respond within business hours"),
    SEV4("Non-critical — handle next business day");

    private final String description;

    IncidentSeverity(String description) {
        this.description = description;
    }

    public String getDescription() { return description; }
}
