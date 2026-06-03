package com.payment.orchestration.shop.entity;

import com.payment.orchestration.common.converter.JsonStringListConverter;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;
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

    @Convert(converter = JsonStringListConverter.class)
    @Column(nullable = false, columnDefinition = "TEXT")
    @Builder.Default
    private List<String> allowedPaymentMethods = List.of("CARD");

    @Column(nullable = false, length = 2)
    @Builder.Default
    private String defaultLanguage = "en";

    @Column(length = 500)
    private String successUrl;

    @Column(length = 500)
    private String cancelUrl;

    @Column(length = 500)
    private String webhookUrl;

    @Column(length = 500)
    private String logoUrl;

    @Column(length = 7)
    private String themeColor;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public static ShopCheckoutSettings defaultFor(Shop shop) {
        return ShopCheckoutSettings.builder()
                .shop(shop)
                .allowedPaymentMethods(List.of("CARD"))
                .defaultLanguage("en")
                .build();
    }
}
