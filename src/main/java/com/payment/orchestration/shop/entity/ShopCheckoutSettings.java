package com.payment.orchestration.shop.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shop_checkout_settings")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopCheckoutSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false, unique = true)
    private Shop shop;

    @Builder.Default private boolean exitIframe                      = false;
    @Builder.Default private boolean backToShopButton               = true;
    @Builder.Default private boolean cancelButton                   = true;
    @Builder.Default private boolean showLogo                       = true;
    @Builder.Default private boolean showShopInfo                   = true;
    @Builder.Default private boolean showDeclineReason              = false;
    @Builder.Default private boolean showCreationDate               = true;
    @Builder.Default private boolean skipCheckoutPage               = false;
    @Builder.Default private boolean customerCards                  = false;
    @Builder.Default private boolean customerProfile                = false;
    @Builder.Default private boolean useJwt                         = true;
    @Builder.Default private boolean preFillCheckoutFields          = true;
    @Builder.Default private int     checkoutTimeoutMinutes         = 30;
    @Builder.Default private int     inProgressTimeoutSec           = 300;
    @Builder.Default private int     cascadingConfirmationTimeoutSec= 30;
    @Builder.Default private int     resultPageRedirectTimeoutSec   = 5;

    @Column(length = 500)
    private String checkoutUrl;

    @Column(length = 100)
    @Builder.Default
    private String checkoutThemeCode = "default";

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public static ShopCheckoutSettings defaultFor(Shop shop) {
        return ShopCheckoutSettings.builder().shop(shop).build();
    }
}
