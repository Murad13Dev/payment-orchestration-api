package com.payment.orchestration.auditlog.repository;

import com.payment.orchestration.auditlog.entity.AuditLog;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("""
            SELECT a FROM AuditLog a
            WHERE (:actorId IS NULL    OR a.actorId = :actorId)
              AND (:entityType IS NULL OR a.entityType = :entityType)
              AND (:entityId IS NULL   OR a.entityId = :entityId)
              AND (:action IS NULL     OR a.action = :action)
              AND (:from IS NULL       OR a.createdAt >= :from)
              AND (:to IS NULL         OR a.createdAt <= :to)
            """)
    Page<AuditLog> findAllWithFilters(@Param("actorId")    UUID actorId,
                                      @Param("entityType") AuditEntityType entityType,
                                      @Param("entityId")   String entityId,
                                      @Param("action")     AuditAction action,
                                      @Param("from")       LocalDateTime from,
                                      @Param("to")         LocalDateTime to,
                                      Pageable pageable);
}
