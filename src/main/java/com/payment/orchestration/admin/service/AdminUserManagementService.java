package com.payment.orchestration.admin.service;

import com.payment.orchestration.admin.dto.*;
import com.payment.orchestration.admin.entity.AdminUser;
import com.payment.orchestration.admin.enums.AdminRole;
import com.payment.orchestration.admin.enums.AdminStatus;
import com.payment.orchestration.admin.repository.AdminUserRepository;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminUserManagementService {

    private static final int TEMP_PASSWORD_BYTES = 18; // 24-char base64

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder     passwordEncoder;
    private final AuditLogService     auditLogService;

    @Transactional
    public AdminUserResponse create(CreateAdminUserRequest request, AdminPrincipal actor) {
        if (adminUserRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.ADMIN_EMAIL_ALREADY_EXISTS);
        }

        String tempPassword = generateTemporaryPassword();

        AdminUser user = AdminUser.builder()
                .email(request.email())
                .fullName(request.fullName())
                .role(request.role())
                .status(AdminStatus.ACTIVE)
                .passwordHash(passwordEncoder.encode(tempPassword))
                .totpEnabled(false)
                .build();

        adminUserRepository.save(user);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.ADMIN_USER, user.getId(),
                AuditAction.CREATE,
                "Admin user created: " + user.getEmail() + " with role " + user.getRole());

        return AdminUserResponse.from(user, tempPassword);
    }

    public PageResponse<AdminUserResponse> list(Pageable pageable) {
        return PageResponse.from(
                adminUserRepository.findAll(pageable).map(AdminUserResponse::from)
        );
    }

    public AdminUserResponse getById(UUID id) {
        return AdminUserResponse.from(findOrThrow(id));
    }

    @Transactional
    public AdminUserResponse disable(UUID targetId, AdminPrincipal actor) {
        guardSelfModification(targetId, actor);

        AdminUser user = findOrThrow(targetId);

        if (user.getStatus() == AdminStatus.DISABLED) {
            return AdminUserResponse.from(user);
        }

        if (user.getRole() == AdminRole.SUPER_ADMIN) {
            long activeSuperAdmins = adminUserRepository
                    .countByRoleAndStatus(AdminRole.SUPER_ADMIN, AdminStatus.ACTIVE);
            if (activeSuperAdmins <= 1) {
                throw new BusinessException(ErrorCode.CANNOT_DISABLE_LAST_SUPER_ADMIN);
            }
        }

        user.setStatus(AdminStatus.DISABLED);
        adminUserRepository.save(user);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.ADMIN_USER, user.getId(),
                AuditAction.DISABLED,
                "Admin user disabled: " + user.getEmail());

        return AdminUserResponse.from(user);
    }

    @Transactional
    public AdminUserResponse enable(UUID targetId, AdminPrincipal actor) {
        guardSelfModification(targetId, actor);

        AdminUser user = findOrThrow(targetId);
        user.setStatus(AdminStatus.ACTIVE);
        adminUserRepository.save(user);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.ADMIN_USER, user.getId(),
                AuditAction.ENABLED,
                "Admin user enabled: " + user.getEmail());

        return AdminUserResponse.from(user);
    }

    @Transactional
    public AdminUserResponse updateRole(UUID targetId, UpdateAdminRoleRequest request, AdminPrincipal actor) {
        guardSelfModification(targetId, actor);

        AdminUser user = findOrThrow(targetId);
        AdminRole oldRole = user.getRole();

        if (oldRole == AdminRole.SUPER_ADMIN && request.role() != AdminRole.SUPER_ADMIN) {
            long activeSuperAdmins = adminUserRepository
                    .countByRoleAndStatus(AdminRole.SUPER_ADMIN, AdminStatus.ACTIVE);
            if (activeSuperAdmins <= 1) {
                throw new BusinessException(ErrorCode.CANNOT_DISABLE_LAST_SUPER_ADMIN);
            }
        }

        user.setRole(request.role());
        adminUserRepository.save(user);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.ADMIN_USER, user.getId(),
                AuditAction.ROLE_CHANGED,
                "Role changed: " + oldRole + " → " + request.role() + " for " + user.getEmail());

        return AdminUserResponse.from(user);
    }

    @Transactional
    public AdminUserResponse resetTwoFa(UUID targetId, AdminPrincipal actor) {
        AdminUser user = findOrThrow(targetId);

        user.setTotpSecret(null);
        user.setTotpEnabled(false);
        adminUserRepository.save(user);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.ADMIN_USER, user.getId(),
                AuditAction.TWO_FA_RESET,
                "2FA reset for: " + user.getEmail());

        return AdminUserResponse.from(user);
    }

    @Transactional
    public void delete(UUID targetId, AdminPrincipal actor) {
        guardSelfModification(targetId, actor);
        AdminUser user = findOrThrow(targetId);

        if (user.getRole() == AdminRole.SUPER_ADMIN) {
            long activeSuperAdmins = adminUserRepository
                    .countByRoleAndStatus(AdminRole.SUPER_ADMIN, AdminStatus.ACTIVE);
            if (activeSuperAdmins <= 1) {
                throw new BusinessException(ErrorCode.CANNOT_DISABLE_LAST_SUPER_ADMIN);
            }
        }

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.ADMIN_USER, user.getId(),
                AuditAction.DELETED,
                "Admin user deleted: " + user.getEmail());

        adminUserRepository.delete(user);
    }

    @Transactional
    public AdminUserResponse updatePermissions(UUID targetId, UpdatePermissionsRequest request, AdminPrincipal actor) {
        AdminUser user = findOrThrow(targetId);

        List<String> custom = request.getCustomPermissions().stream()
                .map(Enum::name)
                .distinct()
                .toList();
        user.setCustomPermissions(custom);
        adminUserRepository.save(user);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.ADMIN_USER, user.getId(),
                AuditAction.PERMISSIONS_UPDATED,
                "Custom permissions updated for: " + user.getEmail());

        return AdminUserResponse.from(user);
    }

    @Transactional
    public AdminUserResponse resetPassword(UUID targetId, ResetPasswordRequest request, AdminPrincipal actor) {
        AdminUser user = findOrThrow(targetId);

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        adminUserRepository.save(user);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.ADMIN_USER, user.getId(),
                AuditAction.PASSWORD_RESET,
                "Password reset for: " + user.getEmail());

        return AdminUserResponse.from(user);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private AdminUser findOrThrow(UUID id) {
        return adminUserRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_USER_NOT_FOUND));
    }

    private void guardSelfModification(UUID targetId, AdminPrincipal actor) {
        if (actor.getId().equals(targetId)) {
            throw new BusinessException(ErrorCode.CANNOT_MODIFY_SELF);
        }
    }

    private String generateTemporaryPassword() {
        byte[] bytes = new byte[TEMP_PASSWORD_BYTES];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
