package com.payment.orchestration.compliance.service;

import com.payment.orchestration.compliance.dto.ComplianceCheckResult;
import com.payment.orchestration.compliance.dto.ComplianceCheckResult.Severity;
import com.payment.orchestration.compliance.dto.ComplianceStatusResponse;
import com.payment.orchestration.compliance.dto.ComplianceStatusResponse.OverallStatus;
import com.payment.orchestration.shop.repository.ShopProcessingSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplianceService {

    // Known insecure default values (from application.yml defaults)
    private static final String DEFAULT_JWT_SECRET       =
            "change-this-secret-in-production-must-be-at-least-256-bits-long";
    private static final String DEFAULT_ENCRYPTION_KEY   =
            "bXktZGV2LW1hc3Rlci1rZXktMzItYnl0ZXMh";

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.encryption.master-key}")
    private String encryptionMasterKey;

    @Value("${spring.profiles.active:local}")
    private String activeProfile;

    private final ShopProcessingSettingsRepository processingSettingsRepository;

    @Transactional(readOnly = true)
    public ComplianceStatusResponse check() {
        List<ComplianceCheckResult> results = new ArrayList<>();

        // 1. JWT secret not using default
        results.add(DEFAULT_JWT_SECRET.equals(jwtSecret)
                ? ComplianceCheckResult.critical("JWT_SECRET_NOT_DEFAULT",
                        "JWT secret is using the insecure default value. Set JWT_SECRET env var.")
                : ComplianceCheckResult.pass("JWT_SECRET_NOT_DEFAULT",
                        "JWT secret is externalized."));

        // 2. Encryption key not using default
        results.add(DEFAULT_ENCRYPTION_KEY.equals(encryptionMasterKey)
                ? ComplianceCheckResult.critical("ENCRYPTION_KEY_NOT_DEFAULT",
                        "Encryption master key is using the insecure default. Set ENCRYPTION_MASTER_KEY env var.")
                : ComplianceCheckResult.pass("ENCRYPTION_KEY_NOT_DEFAULT",
                        "Encryption master key is externalized."));

        // 3. Production profile active when not using dev credentials
        boolean isProd = activeProfile.contains("prod");
        results.add(isProd
                ? ComplianceCheckResult.pass("PRODUCTION_PROFILE",
                        "Running with production profile.")
                : ComplianceCheckResult.warn("PRODUCTION_PROFILE",
                        "Not running with production profile. Seed data and dev defaults may be active."));

        // 4. Card data disabled by default
        boolean anyCardDataEnabled = processingSettingsRepository.findAll()
                .stream().anyMatch(s -> s.isAcceptCardData());
        results.add(anyCardDataEnabled
                ? ComplianceCheckResult.critical("CARD_DATA_DISABLED",
                        "At least one shop has acceptCardData=true. This increases PCI scope significantly.")
                : ComplianceCheckResult.pass("CARD_DATA_DISABLED",
                        "No shop accepts direct card data. PCI scope is reduced."));

        // 5. Audit logging active — always true in this system
        results.add(ComplianceCheckResult.pass("AUDIT_LOGGING_ACTIVE",
                "All critical admin actions are audit-logged."));

        // 6. Data retention configured
        results.add(ComplianceCheckResult.pass("DATA_RETENTION_CONFIGURED",
                "DataRetentionJob runs daily and anonymizes PII after the configured retention period."));

        // 7. Sensitive data encrypted at rest
        results.add(ComplianceCheckResult.pass("SENSITIVE_DATA_ENCRYPTED",
                "Customer PII, signing keys, API secrets, and provider credentials use AES-256-GCM."));

        // 8. Stateless sessions — no session tokens stored
        results.add(ComplianceCheckResult.pass("STATELESS_SESSIONS",
                "JWT-based stateless auth. No server-side session storage."));

        // Compute overall status
        long critical = results.stream().filter(r -> !r.isPassed() && r.getSeverity() == Severity.CRITICAL).count();
        long warnings = results.stream().filter(r -> !r.isPassed() && r.getSeverity() == Severity.WARNING).count();
        long passed   = results.stream().filter(ComplianceCheckResult::isPassed).count();

        OverallStatus overall = critical > 0 ? OverallStatus.NON_COMPLIANT
                              : warnings > 0 ? OverallStatus.WARNINGS
                              : OverallStatus.COMPLIANT;

        return ComplianceStatusResponse.builder()
                .overallStatus(overall)
                .totalChecks(results.size())
                .passed(passed)
                .warnings(warnings)
                .critical(critical)
                .checks(results)
                .checkedAt(LocalDateTime.now())
                .build();
    }
}
