package com.payment.orchestration.apikey.entity;

import com.payment.orchestration.apikey.enums.ApiKeyStatus;
import com.payment.orchestration.shop.entity.Shop;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shop_api_keys")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopApiKey {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @Column(nullable = false)
    private String name;

    // pk_ prefixed — always fully visible in UI
    @Column(length = 100)
    private String publicKey;

    // First 12 chars of secret key — for legacy prefix display
    @Column(nullable = false, length = 20)
    private String keyPrefix;

    // Last 4 chars of secret key — shown after one-time view (e.g. ************cdef)
    @Column(length = 10)
    private String keySuffix;

    // SHA-256 hex hash — plaintext never persisted
    @Column(nullable = false, length = 64, unique = true)
    private String secretHash;

    // AES-256-GCM encrypted secret — used for HMAC signature verification
    @Column(columnDefinition = "TEXT")
    private String secretEncrypted;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApiKeyStatus status = ApiKeyStatus.ACTIVE;

    private LocalDateTime lastUsedAt;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
