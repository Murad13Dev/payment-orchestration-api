package com.payment.orchestration.webhook.provider.entity;

import com.payment.orchestration.webhook.provider.enums.ProviderWebhookStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "provider_webhook_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderWebhookEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String providerCode;

    @Column(length = 255)
    private String providerEventId;

    private UUID paymentId;

    private UUID paymentAttemptId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String rawHeaders;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String rawBody;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProviderWebhookStatus status = ProviderWebhookStatus.RECEIVED;

    @Column(columnDefinition = "TEXT")
    private String processingError;

    @Column(nullable = false, updatable = false)
    private LocalDateTime receivedAt;

    private LocalDateTime processedAt;

    @PrePersist
    void prePersist() {
        receivedAt = LocalDateTime.now();
    }
}
