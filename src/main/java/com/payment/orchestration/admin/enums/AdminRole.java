package com.payment.orchestration.admin.enums;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum AdminRole {

    SUPER_ADMIN(EnumSet.allOf(Permission.class)),

    OPERATIONS_ADMIN(EnumSet.of(
            Permission.MERCHANT_VIEW, Permission.MERCHANT_CREATE, Permission.MERCHANT_UPDATE,
            Permission.PROVIDER_VIEW, Permission.PROVIDER_CREATE, Permission.PROVIDER_UPDATE,
            Permission.PAYMENT_VIEW, Permission.PAYMENT_MANAGE,
            Permission.DISPUTE_VIEW, Permission.DISPUTE_UPDATE,
            Permission.RISK_RULE_VIEW,
            Permission.REPORT_VIEW,
            Permission.AUDIT_VIEW
    )),

    FINANCE_ADMIN(EnumSet.of(
            Permission.PAYMENT_VIEW,
            Permission.SETTLEMENT_VIEW, Permission.SETTLEMENT_CONFIRM, Permission.SETTLEMENT_EXPORT,
            Permission.REPORT_VIEW,
            Permission.AUDIT_VIEW,
            Permission.COMPLIANCE_VIEW
    )),

    SUPPORT_ADMIN(EnumSet.of(
            Permission.MERCHANT_VIEW,
            Permission.PAYMENT_VIEW, Permission.PAYMENT_REFUND,
            Permission.DISPUTE_VIEW,
            Permission.AUDIT_VIEW
    )),

    RISK_ADMIN(EnumSet.of(
            Permission.PAYMENT_VIEW,
            Permission.RISK_RULE_VIEW, Permission.RISK_RULE_UPDATE,
            Permission.DISPUTE_VIEW,
            Permission.AUDIT_VIEW
    )),

    READ_ONLY_ADMIN(EnumSet.of(
            Permission.MERCHANT_VIEW,
            Permission.PROVIDER_VIEW,
            Permission.PAYMENT_VIEW,
            Permission.SETTLEMENT_VIEW,
            Permission.RISK_RULE_VIEW,
            Permission.DISPUTE_VIEW,
            Permission.REPORT_VIEW,
            Permission.AUDIT_VIEW
    ));

    private final Set<Permission> permissions;

    AdminRole(Set<Permission> permissions) {
        this.permissions = Collections.unmodifiableSet(permissions);
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }
}
