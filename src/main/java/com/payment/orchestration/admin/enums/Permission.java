package com.payment.orchestration.admin.enums;

public enum Permission {

    // Merchant & shop management
    MERCHANT_VIEW,
    MERCHANT_CREATE,
    MERCHANT_UPDATE,

    // Provider management
    PROVIDER_VIEW,
    PROVIDER_CREATE,
    PROVIDER_UPDATE,

    // Payments
    PAYMENT_VIEW,
    PAYMENT_REFUND,
    PAYMENT_MANAGE,   // force-fail, refresh-status, and other write operations on payments

    // Settlements & reconciliation
    SETTLEMENT_VIEW,
    SETTLEMENT_CONFIRM,
    SETTLEMENT_EXPORT,

    // Risk management
    RISK_RULE_VIEW,
    RISK_RULE_UPDATE,

    // Disputes / chargebacks
    DISPUTE_VIEW,
    DISPUTE_UPDATE,

    // Reporting & observability
    REPORT_VIEW,

    // Audit trail
    AUDIT_VIEW,

    // Compliance & privacy
    COMPLIANCE_VIEW,

    // Admin user management (EPIC 58)
    ADMIN_USER_MANAGE
}
