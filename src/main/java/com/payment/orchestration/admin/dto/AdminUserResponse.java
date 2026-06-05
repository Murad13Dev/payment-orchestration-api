package com.payment.orchestration.admin.dto;

import com.payment.orchestration.admin.entity.AdminUser;
import com.payment.orchestration.admin.enums.Permission;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record AdminUserResponse(
        UUID          id,
        String        email,
        String        fullName,
        String        role,
        String        status,
        boolean       totpEnabled,
        List<String>  permissions,        // effective permissions (role + custom)
        List<String>  customPermissions,  // only the manually added ones
        LocalDateTime lastLoginAt,
        LocalDateTime createdAt,
        String        temporaryPassword   // non-null only on create; null otherwise
) {
    public static AdminUserResponse from(AdminUser user) {
        return new AdminUserResponse(
                user.getId(), user.getEmail(), user.getFullName(),
                user.getRole().name(), user.getStatus().name(),
                user.isTotpEnabled(),
                resolvePermissions(user),
                user.getCustomPermissions() != null ? user.getCustomPermissions() : new ArrayList<>(),
                user.getLastLoginAt(), user.getCreatedAt(),
                null
        );
    }

    public static AdminUserResponse from(AdminUser user, String temporaryPassword) {
        return new AdminUserResponse(
                user.getId(), user.getEmail(), user.getFullName(),
                user.getRole().name(), user.getStatus().name(),
                user.isTotpEnabled(),
                resolvePermissions(user),
                user.getCustomPermissions() != null ? user.getCustomPermissions() : new ArrayList<>(),
                user.getLastLoginAt(), user.getCreatedAt(),
                temporaryPassword
        );
    }

    private static List<String> resolvePermissions(AdminUser user) {
        Set<String> all = new LinkedHashSet<>();
        for (Permission p : user.getRole().getPermissions()) all.add(p.name());
        if (user.getCustomPermissions() != null) all.addAll(user.getCustomPermissions());
        return new ArrayList<>(all);
    }
}
