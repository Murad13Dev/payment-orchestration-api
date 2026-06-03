package com.payment.orchestration.reconciliation.dto;

import com.payment.orchestration.reconciliation.entity.ReconciliationImport;
import com.payment.orchestration.reconciliation.enums.ReconciliationImportStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class ReconciliationImportResponse {

    private UUID                      id;
    private String                    providerCode;
    private String                    fileName;
    private ReconciliationImportStatus status;
    private LocalDateTime             periodFrom;
    private LocalDateTime             periodTo;
    private int                       totalRecords;
    private int                       matchedCount;
    private int                       mismatchCount;
    private int                       missingInternalCount;
    private int                       missingProviderCount;
    private String                    errorMessage;
    private LocalDateTime             createdAt;
    private LocalDateTime             completedAt;

    public static ReconciliationImportResponse from(ReconciliationImport r) {
        return ReconciliationImportResponse.builder()
                .id(r.getId())
                .providerCode(r.getProviderCode())
                .fileName(r.getFileName())
                .status(r.getStatus())
                .periodFrom(r.getPeriodFrom())
                .periodTo(r.getPeriodTo())
                .totalRecords(r.getTotalRecords())
                .matchedCount(r.getMatchedCount())
                .mismatchCount(r.getMismatchCount())
                .missingInternalCount(r.getMissingInternalCount())
                .missingProviderCount(r.getMissingProviderCount())
                .errorMessage(r.getErrorMessage())
                .createdAt(r.getCreatedAt())
                .completedAt(r.getCompletedAt())
                .build();
    }
}
