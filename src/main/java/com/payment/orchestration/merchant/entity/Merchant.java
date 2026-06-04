package com.payment.orchestration.merchant.entity;

import com.payment.orchestration.businessentity.entity.BusinessEntity;
import com.payment.orchestration.merchant.enums.MerchantOnboardingStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "merchants")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_entity_id", nullable = false, unique = true)
    private BusinessEntity businessEntity;

    private String websiteUrl;

    @Column(length = 4)
    private String mcc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private MerchantOnboardingStatus onboardingStatus = MerchantOnboardingStatus.DRAFT;

    @Column(length = 255)
    private String technicalContactName;

    @Column(length = 255)
    private String technicalContactEmail;

    @Column(length = 50)
    private String technicalContactPhone;

    private LocalDateTime webhookValidatedAt;

    private LocalDateTime goLiveAt;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
