package com.payment.orchestration.admin.controller;

import com.payment.orchestration.admin.entity.AdminUser;
import com.payment.orchestration.admin.enums.AdminRole;
import com.payment.orchestration.admin.repository.AdminUserRepository;
import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.auth.service.TotpService;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/me")
@RequiredArgsConstructor
@Tag(name = "Admin Me", description = "Current admin profile, permissions and 2FA management")
public class AdminMeController {

    private final AdminUserRepository adminUserRepository;
    private final TotpService         totpService;

    // ── Profile ───────────────────────────────────────────────────────────────

    @GetMapping
    @Operation(summary = "Get current admin profile with permissions")
    public ApiResponse<MeResponse> me(@AuthenticationPrincipal AdminPrincipal principal) {
        AdminUser user = findUser(principal.getId());
        AdminRole role = AdminRole.valueOf(principal.getRole());
        Set<String> permissions = role.getPermissions().stream()
                .map(Enum::name)
                .collect(Collectors.toSet());
        return ApiResponse.success(new MeResponse(
                principal.getId(), principal.getEmail(), role.name(), permissions, user.isTotpEnabled()));
    }

    // ── 2FA Setup ──────────────────────────────────────────────────────────────

    @PostMapping("/2fa/setup")
    @Operation(
            summary = "Generate 2FA secret and QR code",
            description = "Returns a TOTP secret and QR code to scan with an authenticator app. "
                    + "The secret is NOT saved yet — call /2fa/enable with a valid code to activate.")
    public ApiResponse<SetupTwoFaResponse> setup(@AuthenticationPrincipal AdminPrincipal principal) {
        String secret = totpService.generateSecret();
        String qrCode;
        try {
            qrCode = totpService.generateQrCodeBase64(secret, principal.getEmail());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Failed to generate QR code: " + e.getMessage());
        }
        return ApiResponse.success(new SetupTwoFaResponse(secret, qrCode));
    }

    @PostMapping("/2fa/enable")
    @Operation(
            summary = "Verify code and enable 2FA",
            description = "Verifies the TOTP code against the provided secret, then saves the secret and enables 2FA.")
    public ApiResponse<Void> enable(
            @Valid @RequestBody EnableTwoFaRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        if (!totpService.verifyCode(request.secret(), request.code())) {
            throw new BusinessException(ErrorCode.INVALID_2FA_CODE);
        }
        AdminUser user = findUser(principal.getId());
        user.setTotpSecret(request.secret());
        user.setTotpEnabled(true);
        adminUserRepository.save(user);
        return ApiResponse.success(null, "2FA enabled successfully. You will need your authenticator app on next login.");
    }

    @DeleteMapping("/2fa/disable")
    @Operation(
            summary = "Disable 2FA for the current user",
            description = "Clears the TOTP secret and disables 2FA. Requires confirmation code from the current authenticator app.")
    public ApiResponse<Void> disable(
            @Valid @RequestBody DisableTwoFaRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        AdminUser user = findUser(principal.getId());
        if (!user.isTotpEnabled()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "2FA is not enabled.");
        }
        if (!totpService.verifyCode(user.getTotpSecret(), request.code())) {
            throw new BusinessException(ErrorCode.INVALID_2FA_CODE, "Invalid verification code.");
        }
        user.setTotpSecret(null);
        user.setTotpEnabled(false);
        adminUserRepository.save(user);
        return ApiResponse.success(null, "2FA disabled.");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private AdminUser findUser(UUID id) {
        return adminUserRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_USER_NOT_FOUND));
    }

    // ── DTOs ──────────────────────────────────────────────────────────────────

    public record MeResponse(UUID id, String email, String role, Set<String> permissions, boolean totpEnabled) {}

    public record SetupTwoFaResponse(String secret, String qrCode) {}

    public record EnableTwoFaRequest(
            @NotBlank String secret,
            @NotBlank @Size(min = 6, max = 6) String code) {}

    public record DisableTwoFaRequest(
            @NotBlank @Size(min = 6, max = 6) String code) {}
}
