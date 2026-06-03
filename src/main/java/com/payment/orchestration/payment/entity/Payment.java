package com.payment.orchestration.payment.entity;

import com.payment.orchestration.checkoutoption.entity.CheckoutOption;
import com.payment.orchestration.risk.enums.RiskDecision;
import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.terminal.entity.PspTerminal;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "payments")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @Column(nullable = false, length = 255)
    private String merchantOrderId;

    /** Amount in smallest currency unit (e.g. 1000 = $10.00) */
    @Column(nullable = false)
    private Long amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.CREATED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentType type = PaymentType.DEPOSIT;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Column(length = 500)
    private String description;

    @Column(length = 1000)
    private String returnUrl;

    @Column(length = 1000)
    private String webhookUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checkout_option_id")
    private CheckoutOption checkoutOption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_connector_id")
    private ShopConnector selectedConnector;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_terminal_id")
    private PspTerminal selectedTerminal;

    @Column(length = 100)
    private String routingGroup;

    /** AES-256-GCM encrypted */
    @Column(columnDefinition = "TEXT")
    private String customerEmail;

    /** AES-256-GCM encrypted */
    @Column(columnDefinition = "TEXT")
    private String customerPhone;

    @Column(length = 45)
    private String customerIp;

    @Column(length = 2)
    private String customerCountry;

    @Enumerated(EnumType.STRING)
    private RiskDecision riskDecision;

    @Convert(converter = com.payment.orchestration.common.converter.JsonMapConverter.class)
    @Column(columnDefinition = "JSONB")
    private Map<String, Object> metadata;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PaymentAttempt> attempts = new ArrayList<>();

    @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PaymentEvent> events = new ArrayList<>();

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
