package com.payment.orchestration.auditlog.repository;

import com.payment.orchestration.auditlog.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long>,
        JpaSpecificationExecutor<AuditLog> {

    @Query(value = """
            SELECT CAST(created_at AS DATE) AS day, COUNT(*) AS cnt
            FROM audit_logs
            WHERE created_at >= :from
            GROUP BY CAST(created_at AS DATE)
            ORDER BY day
            """, nativeQuery = true)
    List<Object[]> countByDayAfter(@Param("from") LocalDateTime from);
}
