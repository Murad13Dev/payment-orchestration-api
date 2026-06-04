package com.payment.orchestration.incident.enums;

public enum IncidentType {

    PROVIDER_DOWN(IncidentSeverity.SEV2,       "provider-down"),
    DB_OUTAGE(IncidentSeverity.SEV1,           "db-outage"),
    WEBHOOK_STORM(IncidentSeverity.SEV3,       "webhook-storm"),
    PAYMENT_STUCK(IncidentSeverity.SEV2,       "payment-stuck"),
    SETTLEMENT_MISMATCH(IncidentSeverity.SEV3, "settlement-mismatch"),
    FRAUD_SPIKE(IncidentSeverity.SEV2,         "fraud-spike"),
    MANUAL(IncidentSeverity.SEV4,              null);

    private final IncidentSeverity defaultSeverity;
    private final String           runbookId;

    IncidentType(IncidentSeverity defaultSeverity, String runbookId) {
        this.defaultSeverity = defaultSeverity;
        this.runbookId       = runbookId;
    }

    public IncidentSeverity getDefaultSeverity() { return defaultSeverity; }
    public String           getRunbookId()        { return runbookId; }
}
