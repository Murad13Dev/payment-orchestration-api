package com.payment.orchestration.consistency.entity;

import com.payment.orchestration.consistency.enums.ConsistencyIssueSeverity;
import com.payment.orchestration.consistency.enums.ConsistencyIssueType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "consistency_issues")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsistencyIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private ConsistencyReport report;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 60)
    private ConsistencyIssueType issueType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private ConsistencyIssueSeverity severity;

    @Column(length = 36)
    private String entityId;

    @Column(length = 30)
    private String entityType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
