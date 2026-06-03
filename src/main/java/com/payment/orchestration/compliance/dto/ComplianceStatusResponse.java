package com.payment.orchestration.compliance.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class ComplianceStatusResponse {

    public enum OverallStatus { COMPLIANT, WARNINGS, NON_COMPLIANT }

    private OverallStatus             overallStatus;
    private int                       totalChecks;
    private long                      passed;
    private long                      warnings;
    private long                      critical;
    private List<ComplianceCheckResult> checks;
    private LocalDateTime             checkedAt;
}
