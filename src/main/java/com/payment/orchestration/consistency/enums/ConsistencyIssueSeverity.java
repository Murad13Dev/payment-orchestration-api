package com.payment.orchestration.consistency.enums;

public enum ConsistencyIssueSeverity {
    CRITICAL,  // requires immediate attention — financial integrity at risk
    WARNING,   // investigate within business hours
    INFO       // informational — monitor but not urgent
}
