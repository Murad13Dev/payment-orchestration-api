package com.payment.orchestration.consistency.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "consistency_reports")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsistencyReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private LocalDateTime runAt;

    private Long durationMs;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "CLEAN";

    @Column(nullable = false)
    @Builder.Default
    private int totalIssues = 0;

    @Column(nullable = false)
    @Builder.Default
    private int criticalCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private int warningCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private int infoCount = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ConsistencyIssue> issues = new ArrayList<>();

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
