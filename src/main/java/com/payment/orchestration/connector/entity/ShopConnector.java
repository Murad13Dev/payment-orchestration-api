package com.payment.orchestration.connector.entity;

import com.payment.orchestration.connector.enums.ConnectorStatus;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.terminal.entity.PspTerminal;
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
@Table(name = "shop_connectors")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopConnector {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "psp_terminal_id", nullable = false)
    private PspTerminal pspTerminal;

    @Column(nullable = false)
    private String name;

    private String paymentMethod;

    @Column(length = 3)
    private String terminalCurrency;

    @Column(nullable = false)
    @Builder.Default
    private int priority = 1;

    @Column(nullable = false)
    @Builder.Default
    private int weight = 100;

    @Column(precision = 10, scale = 4)
    @Builder.Default
    private BigDecimal dpMinCommission = BigDecimal.ZERO;

    @Column(precision = 5, scale = 4)
    @Builder.Default
    private BigDecimal dpCommissionPercent = BigDecimal.ZERO;

    @Column(precision = 10, scale = 4)
    @Builder.Default
    private BigDecimal wdMinCommission = BigDecimal.ZERO;

    @Column(precision = 5, scale = 4)
    @Builder.Default
    private BigDecimal wdCommissionPercent = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ConnectorStatus status = ConnectorStatus.ACTIVE;

    @OneToMany(mappedBy = "connector", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ConnectorFilter> filters = new ArrayList<>();

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
