package com.payment.orchestration.compliance.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplianceCheckResult {

    public enum Severity { INFO, WARNING, CRITICAL }

    private String   checkName;
    private boolean  passed;
    private Severity severity;
    private String   message;

    public static ComplianceCheckResult pass(String name, String message) {
        return ComplianceCheckResult.builder()
                .checkName(name).passed(true)
                .severity(Severity.INFO).message(message).build();
    }

    public static ComplianceCheckResult warn(String name, String message) {
        return ComplianceCheckResult.builder()
                .checkName(name).passed(false)
                .severity(Severity.WARNING).message(message).build();
    }

    public static ComplianceCheckResult critical(String name, String message) {
        return ComplianceCheckResult.builder()
                .checkName(name).passed(false)
                .severity(Severity.CRITICAL).message(message).build();
    }
}
