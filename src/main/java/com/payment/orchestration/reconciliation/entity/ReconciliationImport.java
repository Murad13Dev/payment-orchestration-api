package com.payment.orchestration.reconciliation.entity;

import com.payment.orchestration.reconciliation.enums.ReconciliationImportStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reconciliation_imports")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationImport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String providerCode;

    @Column(nullable = false, length = 500)
    private String fileName;

    private Long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ReconciliationImportStatus status = ReconciliationImportStatus.UPLOADED;

    private LocalDateTime periodFrom;
    private LocalDateTime periodTo;

    @Builder.Default private int totalRecords         = 0;
    @Builder.Default private int matchedCount         = 0;
    @Builder.Default private int mismatchCount        = 0;
    @Builder.Default private int missingInternalCount = 0;
    @Builder.Default private int missingProviderCount = 0;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private UUID createdBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime completedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
