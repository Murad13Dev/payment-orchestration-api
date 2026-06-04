package com.payment.orchestration.admin.dto;

import com.payment.orchestration.admin.entity.AdminUser;

import java.time.LocalDateTime;
import java.util.UUID;

public record AdminUserResponse(
        UUID          id,
        String        email,
        String        fullName,
        String        role,
        String        status,
        boolean       totpEnabled,
        LocalDateTime lastLoginAt,
        LocalDateTime createdAt,
        String        temporaryPassword   // non-null only on create / password-reset; null otherwise
) {
    public static AdminUserResponse from(AdminUser user) {
        return new AdminUserResponse(
                user.getId(), user.getEmail(), user.getFullName(),
                user.getRole().name(), user.getStatus().name(),
                user.isTotpEnabled(), user.getLastLoginAt(), user.getCreatedAt(),
                null
        );
    }

    public static AdminUserResponse from(AdminUser user, String temporaryPassword) {
        return new AdminUserResponse(
                user.getId(), user.getEmail(), user.getFullName(),
                user.getRole().name(), user.getStatus().name(),
                user.isTotpEnabled(), user.getLastLoginAt(), user.getCreatedAt(),
                temporaryPassword
        );
    }
}
