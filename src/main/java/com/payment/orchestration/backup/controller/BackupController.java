package com.payment.orchestration.backup.controller;

import com.payment.orchestration.backup.config.BackupProperties;
import com.payment.orchestration.backup.dto.BackupRecordResponse;
import com.payment.orchestration.backup.dto.BackupStatusResponse;
import com.payment.orchestration.backup.dto.CreateBackupRecordRequest;
import com.payment.orchestration.backup.entity.BackupRecord;
import com.payment.orchestration.backup.enums.BackupStatus;
import com.payment.orchestration.backup.enums.BackupType;
import com.payment.orchestration.backup.repository.BackupRecordRepository;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.common.util.PageUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/backup")
@RequiredArgsConstructor
@Tag(name = "Backup Monitoring", description = "View backup history and health. Backup execution is managed externally by cron scripts — this panel provides visibility only.")
public class BackupController {

    private static final String RESTORE_RUNBOOK =
            "Restore steps: (1) Stop app. (2) pg_restore -d payment_orchestration <dump_file>. "
            + "(3) Verify row counts match pre-backup state. (4) Restore file storage from backup. "
            + "(5) Confirm DB and file storage timestamps are consistent. (6) Start app and run smoke tests. "
            + "Full runbook: see INCIDENT_RESPONSE.md in ops repository.";

    private final BackupRecordRepository backupRepository;
    private final BackupProperties       backupProps;

    @GetMapping("/status")
    @PreAuthorize("hasAuthority('COMPLIANCE_VIEW')")
    @Operation(
            summary = "Overall backup status and latest record per type",
            description = "Shows latest successful backup for each type and overall health. "
                    + "Health is DOWN if any backup is older than the configured threshold.")
    public ApiResponse<BackupStatusResponse> status() {
        Map<String, BackupRecordResponse> latestPerType = new LinkedHashMap<>();
        boolean healthy = true;

        for (BackupType type : BackupType.values()) {
            int maxAge = type == BackupType.FILE_STORAGE
                    ? backupProps.getFileStorageMaxAgeHours()
                    : backupProps.getDbFullMaxAgeHours();

            var latest = backupRepository
                    .findTopByBackupTypeAndStatusOrderByCompletedAtDesc(type, BackupStatus.SUCCESS)
                    .orElse(null);

            if (latest != null) {
                latestPerType.put(type.name(), BackupRecordResponse.from(latest));
                if (latest.ageMinutes() > maxAge * 60L) healthy = false;
            } else {
                latestPerType.put(type.name(), null);
            }
        }

        return ApiResponse.success(new BackupStatusResponse(
                healthy ? "HEALTHY" : "STALE",
                latestPerType,
                RESTORE_RUNBOOK
        ));
    }

    @GetMapping("/history")
    @PreAuthorize("hasAuthority('COMPLIANCE_VIEW')")
    @Operation(summary = "Paginated backup history across all types")
    public ApiResponse<PageResponse<BackupRecordResponse>> history(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(PageResponse.from(
                backupRepository.findAllByOrderByCreatedAtDesc(
                        PageUtils.of(page, size, Sort.by("createdAt").descending()))
                        .map(BackupRecordResponse::from)
        ));
    }

    @PostMapping("/record")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ADMIN_USER_MANAGE')")
    @Operation(
            summary = "Register a backup event",
            description = "Allows backup scripts or SUPER_ADMIN to register a completed backup. "
                    + "External scripts can INSERT directly into backup_history via psql instead.")
    public ApiResponse<BackupRecordResponse> record(
            @Valid @RequestBody CreateBackupRecordRequest request) {
        BackupRecord record = BackupRecord.builder()
                .backupType(request.backupType())
                .status(request.status())
                .sizeBytes(request.sizeBytes())
                .storageLocation(request.storageLocation())
                .checksum(request.checksum())
                .notes(request.notes())
                .startedAt(request.startedAt())
                .completedAt(request.completedAt() != null ? request.completedAt() : LocalDateTime.now())
                .build();
        return ApiResponse.success(
                BackupRecordResponse.from(backupRepository.save(record)),
                "Backup record registered.");
    }
}
