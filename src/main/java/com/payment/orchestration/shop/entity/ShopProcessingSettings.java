package com.payment.orchestration.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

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

    @Column(nullable = false)
    @Builder.Default
    private boolean acceptCardData = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean terminalViaApi = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean terminalAmountViaApi = false;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public static ShopProcessingSettings defaultFor(Shop shop) {
        return ShopProcessingSettings.builder()
                .shop(shop)
                .acceptCardData(false)
                .terminalViaApi(false)
                .terminalAmountViaApi(false)
                .build();
    }
}
