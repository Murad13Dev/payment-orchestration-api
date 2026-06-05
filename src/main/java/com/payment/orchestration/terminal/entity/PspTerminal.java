package com.payment.orchestration.terminal.entity;

import com.payment.orchestration.common.converter.JsonMapConverter;
import com.payment.orchestration.provider.entity.Provider;
import com.payment.orchestration.terminal.enums.PspTerminalStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "psp_terminals")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PspTerminal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String providerBrand;

    private String description;

    @Convert(converter = JsonMapConverter.class)
    @Column(nullable = false, columnDefinition = "TEXT")
    private Map<String, Object> credentials;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PspTerminalStatus status = PspTerminalStatus.ACTIVE;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
