package com.payment.orchestration.shop.entity;

import com.payment.orchestration.merchant.entity.Merchant;
import com.payment.orchestration.shop.enums.ShopStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shops")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Shop {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(nullable = false)
    private String name;

    private String displayName;

    private String description;

    @Column(length = 500)
    private String url;

    @Column(length = 2)
    private String addressCountry;

    @Column(length = 500)
    private String returnUrl;

    @Column(length = 500)
    private String webhookUrl;

    // AES-256-GCM encrypted signing key
    @Column(nullable = false)
    private String signingKey;

    // First 12 chars of the plain-text key — safe to display in UI
    @Column(length = 20)
    private String signingKeyPrefix;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ShopStatus status = ShopStatus.ACTIVE;

    /**
     * When true, payments from this shop are routed to the MOCK provider regardless
     * of configured connectors. Used during merchant onboarding / testing phase.
     * Set to false before merchant goes LIVE.
     */
    @Column(nullable = false)
    @Builder.Default
    private boolean testMode = false;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
