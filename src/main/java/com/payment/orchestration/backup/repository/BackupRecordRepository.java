package com.payment.orchestration.backup.repository;

import com.payment.orchestration.backup.entity.BackupRecord;
import com.payment.orchestration.backup.enums.BackupStatus;
import com.payment.orchestration.backup.enums.BackupType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface BackupRecordRepository extends JpaRepository<BackupRecord, UUID> {

    Optional<BackupRecord> findTopByBackupTypeAndStatusOrderByCompletedAtDesc(
            BackupType type, BackupStatus status);

    @Query("""
            SELECT b FROM BackupRecord b
            WHERE b.backupType = :type
              AND b.status = :status
              AND b.completedAt >= :since
            ORDER BY b.completedAt DESC
            """)
    Optional<BackupRecord> findLatestSuccessful(
            @Param("type") BackupType type,
            @Param("status") BackupStatus status,
            @Param("since") LocalDateTime since);

    Page<BackupRecord> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
