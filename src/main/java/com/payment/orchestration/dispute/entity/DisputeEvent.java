package com.payment.orchestration.dispute.entity;

import com.payment.orchestration.dispute.enums.DisputeActor;
import com.payment.orchestration.dispute.enums.DisputeEventType;
import com.payment.orchestration.dispute.enums.DisputeStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "dispute_events")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DisputeEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispute_id", nullable = false)
    private Dispute dispute;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DisputeEventType eventType;

    @Enumerated(EnumType.STRING)
    private DisputeStatus oldStatus;

    @Enumerated(EnumType.STRING)
    private DisputeStatus newStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private DisputeActor actor = DisputeActor.ADMIN;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
