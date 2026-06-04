package com.payment.orchestration.auditlog.controller;

import com.payment.orchestration.auditlog.dto.AuditLogResponse;
import com.payment.orchestration.auditlog.entity.AuditLog;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.repository.AuditLogRepository;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import com.payment.orchestration.common.util.PageUtils;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

@RestController
@RequestMapping("/admin/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('AUDIT_VIEW')")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponse>>> list(
            @RequestParam(required = false) UUID actorId,
            @RequestParam(required = false) AuditEntityType entityType,
            @RequestParam(required = false) String entityId,
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size) {

        Specification<AuditLog> spec = buildSpec(actorId, entityType, entityId, action, from, to);
        PageRequest pageable = PageUtils.of(page, size, Sort.by("createdAt").descending());
        PageResponse<AuditLogResponse> result = PageResponse.from(
                auditLogRepository.findAll(spec, pageable).map(AuditLogResponse::from)
        );
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    private Specification<AuditLog> buildSpec(UUID actorId, AuditEntityType entityType,
                                               String entityId, AuditAction action,
                                               LocalDateTime from, LocalDateTime to) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            if (actorId    != null) predicates.add(cb.equal(root.get("actorId"), actorId));
            if (entityType != null) predicates.add(cb.equal(root.get("entityType"), entityType));
            if (entityId   != null && !entityId.isBlank()) predicates.add(cb.equal(root.get("entityId"), entityId));
            if (action     != null) predicates.add(cb.equal(root.get("action"), action));
            if (from       != null) predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            if (to         != null) predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
