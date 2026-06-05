package com.payment.orchestration.admin.entity;

import com.payment.orchestration.admin.enums.AdminRole;
import com.payment.orchestration.admin.enums.AdminStatus;
import com.payment.orchestration.admin.enums.Permission;
import com.payment.orchestration.common.converter.JsonStringListConverter;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "admin_users")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AdminRole role = AdminRole.OPERATIONS_ADMIN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AdminStatus status = AdminStatus.ACTIVE;

    private String totpSecret;

    @Column(nullable = false)
    @Builder.Default
    private boolean totpEnabled = false;

    /** Extra permissions granted beyond what the role provides. */
    @Convert(converter = JsonStringListConverter.class)
    @Column(columnDefinition = "TEXT")
    @Builder.Default
    private List<String> customPermissions = new ArrayList<>();

    private LocalDateTime lastLoginAt;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public boolean isActive() {
        return this.status == AdminStatus.ACTIVE;
    }
}
