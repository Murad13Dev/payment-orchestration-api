package com.payment.orchestration.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@Profile("prod")
@Order(Integer.MIN_VALUE)
public class StartupConfigValidator implements ApplicationRunner {

    private static final String DEV_JWT_SECRET       = "change-this-secret-in-production-must-be-at-least-256-bits-long";
    private static final String DEV_ENCRYPTION_KEY   = "bXktZGV2LW1hc3Rlci1rZXktMzItYnl0ZXMh";
    private static final String DEV_ADMIN_PASSWORD   = "Admin@123456!";
    private static final String DEV_DB_PASSWORD      = "payment_pass";
    private static final int    MIN_JWT_SECRET_LENGTH = 32;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.encryption.master-key}")
    private String encryptionMasterKey;

    @Value("${app.admin.default-password}")
    private String adminPassword;

    @Value("${app.provider.environment}")
    private String providerEnvironment;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Override
    public void run(ApplicationArguments args) {
        List<String> violations = new ArrayList<>();

        if (DEV_JWT_SECRET.equals(jwtSecret)) {
            violations.add("JWT_SECRET is the development default — generate a cryptographically secure random string (min 256 bits)");
        } else if (jwtSecret.length() < MIN_JWT_SECRET_LENGTH) {
            violations.add("JWT_SECRET is too short (" + jwtSecret.length() + " chars) — minimum " + MIN_JWT_SECRET_LENGTH + " characters required");
        }

        if (DEV_ENCRYPTION_KEY.equals(encryptionMasterKey)) {
            violations.add("ENCRYPTION_MASTER_KEY is the development default — generate a real Base64-encoded AES-256 key");
        }

        if (DEV_ADMIN_PASSWORD.equals(adminPassword)) {
            violations.add("ADMIN_PASSWORD is the development default — set a strong unique password via env var");
        }

        if (DEV_DB_PASSWORD.equals(dbPassword)) {
            violations.add("DB_PASSWORD is the development default — use a strong database password in production");
        }

        if (!"PRODUCTION".equalsIgnoreCase(providerEnvironment)) {
            violations.add("PROVIDER_ENVIRONMENT is '" + providerEnvironment + "' — must be 'PRODUCTION' to process real payments");
        }

        if (!violations.isEmpty()) {
            log.error("╔══════════════════════════════════════════════════════════════╗");
            log.error("║   STARTUP ABORTED — Production configuration violations      ║");
            log.error("╚══════════════════════════════════════════════════════════════╝");
            violations.forEach(v -> log.error("  ✗  {}", v));
            log.error("Resolve all violations before starting in production mode.");
            throw new IllegalStateException(
                    "Production startup blocked: " + violations.size() + " configuration violation(s). See logs above."
            );
        }

        log.info("Production configuration validation passed — all critical secrets verified.");
    }
}
