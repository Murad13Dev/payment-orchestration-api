package com.payment.orchestration.auditlog.enums;

public enum AuditAction {
    LOGIN,
    LOGOUT,
    CREATE,
    UPDATE,
    STATUS_CHANGED,
    SIGNING_KEY_REGENERATED,
    FILTERS_UPDATED,
    ADDITIONAL_FIELDS_UPDATED,
    ROLE_CHANGED,
    PASSWORD_RESET,
    TWO_FA_RESET,
    DISABLED,
    ENABLED,
    DELETED,
    PERMISSIONS_UPDATED
}
