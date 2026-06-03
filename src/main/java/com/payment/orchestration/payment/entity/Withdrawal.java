package com.payment.orchestration.payment.entity;

import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.common.converter.JsonMapConverter;
import com.payment.orchestration.payment.enums.WithdrawalStatus;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.terminal.entity.PspTerminal;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "withdrawals")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Withdrawal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @Column(nullable = false, length = 255)
    private String merchantWithdrawalId;

    @Column(nullable = false)
    private Long amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private WithdrawalStatus status = WithdrawalStatus.CREATED;

    @Column(length = 500)
    private String description;

    @Column(length = 255)
    private String beneficiaryName;

    /** AES-256-GCM encrypted */
    @Column(columnDefinition = "TEXT")
    private String beneficiaryAccount;

    @Column(length = 1000)
    private String webhookUrl;

    @Column(length = 100)
    private String routingGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_connector_id")
    private ShopConnector selectedConnector;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_terminal_id")
    private PspTerminal selectedTerminal;

    @Convert(converter = JsonMapConverter.class)
    @Column(columnDefinition = "JSONB")
    private Map<String, Object> metadata;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
