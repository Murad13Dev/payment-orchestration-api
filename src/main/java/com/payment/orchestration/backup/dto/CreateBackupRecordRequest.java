package com.payment.orchestration.backup.dto;

import com.payment.orchestration.backup.enums.BackupStatus;
import com.payment.orchestration.backup.enums.BackupType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateBackupRecordRequest(
        @NotNull BackupType    backupType,
        @NotNull BackupStatus  status,
        Long                   sizeBytes,
        String                 storageLocation,
        String                 checksum,
        String                 notes,
        @NotNull LocalDateTime startedAt,
        LocalDateTime          completedAt
) {}
