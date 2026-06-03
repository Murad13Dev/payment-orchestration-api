package com.payment.orchestration.businessentity.entity;

import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.businessentity.enums.EntityType;
import com.payment.orchestration.businessentity.enums.RegistrationFlow;
import com.payment.orchestration.merchant.entity.Merchant;
import com.payment.orchestration.provider.entity.Provider;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "business_entities")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntityType entityType;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    private RegistrationFlow registrationFlow;

    private String registrationNo;
    private String registryName;
    private LocalDate registrationDate;

    @Column(length = 2)
    private String country;

    private String registeredAddress;
    private String contactEmail;
    private String businessEmail;
    private String contactPhone;

    @Column(length = 3)
    @Builder.Default
    private String baseCurrency = "USD";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private BusinessEntityStatus status = BusinessEntityStatus.ACTIVE;

    // Optional child references — used for unified listing
    @OneToOne(mappedBy = "businessEntity", fetch = FetchType.LAZY)
    private Merchant merchant;

    @OneToOne(mappedBy = "businessEntity", fetch = FetchType.LAZY)
    private Provider provider;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
