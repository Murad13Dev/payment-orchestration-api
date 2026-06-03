package com.payment.orchestration.risk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "blocked_emails")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockedEmail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 255)
    private String email;

    /** NULL = global block */
    private UUID shopId;

    @Column(length = 500)
    private String reason;

    private UUID createdBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist void prePersist() { createdAt = LocalDateTime.now(); }
}
