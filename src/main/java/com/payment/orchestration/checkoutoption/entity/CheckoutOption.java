package com.payment.orchestration.checkoutoption.entity;

import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.shop.entity.Shop;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "checkout_options")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutOption {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @Column(nullable = false)
    private String name;

    private String customName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentType paymentType = PaymentType.DEPOSIT;

    @Column(length = 3)
    private String currency;

    @Column(precision = 19, scale = 4)
    private BigDecimal minAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal maxAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal predefinedAmount1;

    @Column(precision = 19, scale = 4)
    private BigDecimal predefinedAmount2;

    @Column(precision = 19, scale = 4)
    private BigDecimal predefinedAmount3;

    @Column(precision = 19, scale = 4)
    private BigDecimal defaultAmount;

    @Column(length = 2)
    private String customerCountry;

    private String routingGroup;

    @Column(length = 500)
    private String footerText;

    @Column(length = 500)
    private String iconUrl;

    @Column(length = 500)
    private String description;

    @Builder.Default
    private boolean exitIframe = false;

    @Column(nullable = false)
    @Builder.Default
    private int sortOrder = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connector_id")
    private ShopConnector connector;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CheckoutOptionStatus status = CheckoutOptionStatus.ENABLED;

    @OneToMany(mappedBy = "checkoutOption", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    @Builder.Default
    private List<CheckoutOptionAdditionalField> additionalFields = new ArrayList<>();

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
