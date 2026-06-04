package com.payment.orchestration.consistency.dto;

import com.payment.orchestration.consistency.entity.ConsistencyIssue;
import com.payment.orchestration.consistency.entity.ConsistencyReport;
import com.payment.orchestration.consistency.enums.ConsistencyIssueSeverity;
import com.payment.orchestration.consistency.enums.ConsistencyIssueType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ConsistencyReportResponse(
        UUID                  id,
        LocalDateTime         runAt,
        Long                  durationMs,
        String                status,
        int                   totalIssues,
        int                   criticalCount,
        int                   warningCount,
        int                   infoCount,
        List<IssueDto>        issues
) {
    public record IssueDto(
            UUID                      id,
            ConsistencyIssueType      issueType,
            ConsistencyIssueSeverity  severity,
            String                    entityId,
            String                    entityType,
            String                    description
    ) {
        static IssueDto from(ConsistencyIssue i) {
            return new IssueDto(i.getId(), i.getIssueType(), i.getSeverity(),
                    i.getEntityId(), i.getEntityType(), i.getDescription());
        }
    }

    public static ConsistencyReportResponse from(ConsistencyReport r) {
        return new ConsistencyReportResponse(
                r.getId(), r.getRunAt(), r.getDurationMs(), r.getStatus(),
                r.getTotalIssues(), r.getCriticalCount(), r.getWarningCount(), r.getInfoCount(),
                r.getIssues().stream().map(IssueDto::from).toList()
        );
    }

    public static ConsistencyReportResponse summary(ConsistencyReport r) {
        return new ConsistencyReportResponse(
                r.getId(), r.getRunAt(), r.getDurationMs(), r.getStatus(),
                r.getTotalIssues(), r.getCriticalCount(), r.getWarningCount(), r.getInfoCount(),
                List.of()
        );
    }
}
