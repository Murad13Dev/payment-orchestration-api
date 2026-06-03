package com.payment.orchestration.compliance;

import com.payment.orchestration.compliance.dto.ComplianceCheckResult;
import com.payment.orchestration.compliance.dto.ComplianceStatusResponse;
import com.payment.orchestration.compliance.service.ComplianceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ComplianceStartupLogger {

    private final ComplianceService complianceService;

    @EventListener(ApplicationReadyEvent.class)
    public void logComplianceStatus() {
        try {
            ComplianceStatusResponse status = complianceService.check();

            if (status.getOverallStatus() == ComplianceStatusResponse.OverallStatus.COMPLIANT) {
                log.info("✓ Compliance status: COMPLIANT ({} checks passed)", status.getPassed());
                return;
            }

            log.warn("⚠ Compliance status: {} — {}/{} checks passed, {} warnings, {} critical",
                    status.getOverallStatus(),
                    status.getPassed(), status.getTotalChecks(),
                    status.getWarnings(), status.getCritical());

            status.getChecks().stream()
                    .filter(c -> !c.isPassed())
                    .forEach(c -> {
                        if (c.getSeverity() == ComplianceCheckResult.Severity.CRITICAL) {
                            log.error("  [CRITICAL] {}: {}", c.getCheckName(), c.getMessage());
                        } else {
                            log.warn("  [WARNING]  {}: {}", c.getCheckName(), c.getMessage());
                        }
                    });
        } catch (Exception e) {
            log.warn("Compliance startup check skipped: {}", e.getMessage());
        }
    }
}
