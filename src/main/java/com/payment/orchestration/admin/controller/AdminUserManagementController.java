package com.payment.orchestration.admin.controller;

import com.payment.orchestration.admin.dto.*;
import com.payment.orchestration.admin.service.AdminUserManagementService;
import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import com.payment.orchestration.common.util.PageUtils;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN_USER_MANAGE')")
@Tag(name = "Admin User Management", description = "SUPER_ADMIN: create, disable, role assignment and 2FA reset for admin accounts")
public class AdminUserManagementController {

    private final AdminUserManagementService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a new admin user",
            description = "Creates the account and returns a one-time temporary password. The user must change it on first login.")
    public ApiResponse<AdminUserResponse> create(
            @Valid @RequestBody CreateAdminUserRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(service.create(request, principal),
                "Admin user created. Share the temporary password securely — it will not be shown again.");
    }

    @GetMapping
    @Operation(summary = "List all admin users")
    public ApiResponse<PageResponse<AdminUserResponse>> list(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageable = PageUtils.of(page, size, Sort.by("createdAt").descending());
        return ApiResponse.success(service.list(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get admin user detail")
    public ApiResponse<AdminUserResponse> getById(@PathVariable UUID id) {
        return ApiResponse.success(service.getById(id));
    }

    @PatchMapping("/{id}/disable")
    @Operation(
            summary = "Disable an admin user",
            description = "Disabled users cannot login. The last active SUPER_ADMIN cannot be disabled.")
    public ApiResponse<AdminUserResponse> disable(
            @PathVariable UUID id,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(service.disable(id, principal));
    }

    @PatchMapping("/{id}/enable")
    @Operation(summary = "Re-enable a disabled admin user")
    public ApiResponse<AdminUserResponse> enable(
            @PathVariable UUID id,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(service.enable(id, principal));
    }

    @PatchMapping("/{id}/role")
    @Operation(
            summary = "Change admin user role",
            description = "Role changes are audited. Demoting the last SUPER_ADMIN is blocked.")
    public ApiResponse<AdminUserResponse> updateRole(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAdminRoleRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(service.updateRole(id, request, principal));
    }

    @PostMapping("/{id}/reset-2fa")
    @Operation(
            summary = "Reset admin 2FA",
            description = "Clears the TOTP secret. The user will be prompted to re-enroll 2FA on next login.")
    public ApiResponse<AdminUserResponse> resetTwoFa(
            @PathVariable UUID id,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(service.resetTwoFa(id, principal),
                "2FA has been reset. The user must re-enroll on next login.");
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Permanently delete an admin user")
    public void delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal AdminPrincipal principal) {
        service.delete(id, principal);
    }

    @PatchMapping("/{id}/permissions")
    @Operation(summary = "Update custom permissions for a user (adds to role defaults)")
    public ApiResponse<AdminUserResponse> updatePermissions(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePermissionsRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(service.updatePermissions(id, request, principal),
                "Permissions updated successfully.");
    }

    @PostMapping("/{id}/reset-password")
    @Operation(
            summary = "Reset admin password",
            description = "Sets a new password for the admin. All existing sessions remain valid until token expiry.")
    public ApiResponse<AdminUserResponse> resetPassword(
            @PathVariable UUID id,
            @Valid @RequestBody ResetPasswordRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(service.resetPassword(id, request, principal),
                "Password has been reset successfully.");
    }
}
