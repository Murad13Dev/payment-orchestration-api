package com.payment.orchestration.shop.entity;

import com.payment.orchestration.shop.enums.CaptureMode;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shop_processing_settings")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopProcessingSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false, unique = true)
    private Shop shop;

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String defaultCurrency = "USD";

    @Column(precision = 19, scale = 4)
    private BigDecimal minAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal maxAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CaptureMode captureMode = CaptureMode.AUTO;

    @Column(nullable = false)
    @Builder.Default
    private boolean threeDsEnabled = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean retryEnabled = true;

    @Column(nullable = false)
    @Builder.Default
    private int retryAttempts = 3;

    private String descriptor;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public static ShopProcessingSettings defaultFor(Shop shop) {
        return ShopProcessingSettings.builder()
                .shop(shop)
                .defaultCurrency("USD")
                .captureMode(CaptureMode.AUTO)
                .threeDsEnabled(false)
                .retryEnabled(true)
                .retryAttempts(3)
                .build();
    }
}
