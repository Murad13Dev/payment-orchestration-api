package com.payment.orchestration.backup.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Controls backup monitoring thresholds for the BackupHealthIndicator.
 *
 * These do NOT configure the backup process itself — that is handled by
 * external scripts (pg_dump cron jobs, cloud backup agents, etc.).
 * The application only MONITORS by reading from backup_history table.
 */
@Component
@ConfigurationProperties(prefix = "app.backup")
@Getter
@Setter
public class BackupProperties {

    /**
     * Hours since last successful DB_FULL backup before health indicator reports DOWN.
     * Default: 26h allows for a daily backup + 2h window.
     */
    private int dbFullMaxAgeHours = 26;

    /**
     * Hours since last successful FILE_STORAGE backup before health indicator reports DOWN.
     */
    private int fileStorageMaxAgeHours = 26;

    /**
     * If true, health indicator DOWN state also marks Spring Boot health as DOWN (affects /actuator/health).
     * Set to false if you want backup warnings to be non-fatal for load balancer health checks.
     */
    private boolean failHealthOnStaleBackup = true;
}
