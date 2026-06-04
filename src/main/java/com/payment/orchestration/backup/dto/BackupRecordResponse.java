package com.payment.orchestration.backup.dto;

import com.payment.orchestration.backup.entity.BackupRecord;
import com.payment.orchestration.backup.enums.BackupStatus;
import com.payment.orchestration.backup.enums.BackupType;

import java.time.LocalDateTime;
import java.util.UUID;

public record BackupRecordResponse(
        UUID           id,
        BackupType     backupType,
        BackupStatus   status,
        Long           sizeBytes,
        String         storageLocation,
        String         checksum,
        String         notes,
        LocalDateTime  startedAt,
        LocalDateTime  completedAt,
        Long           ageMinutes,
        LocalDateTime  createdAt
) {
    public static BackupRecordResponse from(BackupRecord r) {
        return new BackupRecordResponse(
                r.getId(), r.getBackupType(), r.getStatus(),
                r.getSizeBytes(), r.getStorageLocation(), r.getChecksum(),
                r.getNotes(), r.getStartedAt(), r.getCompletedAt(),
                r.getCompletedAt() != null ? r.ageMinutes() : null,
                r.getCreatedAt()
        );
    }
}
