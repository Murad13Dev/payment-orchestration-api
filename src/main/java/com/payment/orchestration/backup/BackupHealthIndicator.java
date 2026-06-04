package com.payment.orchestration.backup;

import com.payment.orchestration.backup.config.BackupProperties;
import com.payment.orchestration.backup.enums.BackupStatus;
import com.payment.orchestration.backup.enums.BackupType;
import com.payment.orchestration.backup.repository.BackupRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Component("backup")
@RequiredArgsConstructor
public class BackupHealthIndicator implements HealthIndicator {

    private final BackupRecordRepository backupRepository;
    private final BackupProperties       backupProps;

    @Override
    public Health health() {
        Map<String, Object> details = new LinkedHashMap<>();
        boolean healthy = true;

        healthy &= checkType(BackupType.DB_FULL,       backupProps.getDbFullMaxAgeHours(),       details);
        healthy &= checkType(BackupType.FILE_STORAGE,  backupProps.getFileStorageMaxAgeHours(),   details);

        if (healthy) {
            return Health.up().withDetails(details).build();
        }

        return (backupProps.isFailHealthOnStaleBackup() ? Health.down() : Health.outOfService())
                .withDetails(details)
                .build();
    }

    private boolean checkType(BackupType type, int maxAgeHours, Map<String, Object> details) {
        LocalDateTime since = LocalDateTime.now().minusHours(maxAgeHours);
        var latest = backupRepository.findLatestSuccessful(type, BackupStatus.SUCCESS, since);

        String key = type.name().toLowerCase();
        if (latest.isEmpty()) {
            // Check if there's ANY record (vs no backup configured yet)
            var anyRecord = backupRepository
                    .findTopByBackupTypeAndStatusOrderByCompletedAtDesc(type, BackupStatus.SUCCESS);

            if (anyRecord.isEmpty()) {
                details.put(key, "NO_RECORD — backup never run or not yet registered");
                // Not necessarily a failure on fresh install
                return true;
            }

            long ageHours = anyRecord.get().ageMinutes() / 60;
            details.put(key, "STALE — last success " + ageHours + "h ago (threshold: " + maxAgeHours + "h)");
            return false;
        }

        long ageMinutes = latest.get().ageMinutes();
        details.put(key, "OK — last success " + ageMinutes + " min ago");
        return true;
    }
}
