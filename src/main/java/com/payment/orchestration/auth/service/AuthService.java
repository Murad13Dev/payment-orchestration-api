package com.payment.orchestration.auth.service;

import com.payment.orchestration.admin.entity.AdminUser;
import com.payment.orchestration.admin.repository.AdminUserRepository;
import com.payment.orchestration.auth.dto.AuthResponse;
import com.payment.orchestration.auth.dto.LoginRequest;
import com.payment.orchestration.auth.dto.RefreshTokenRequest;
import com.payment.orchestration.auth.dto.VerifyTwoFaRequest;
import com.payment.orchestration.auth.security.JwtService;
import com.payment.orchestration.auth.security.RefreshTokenService;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder     passwordEncoder;
    private final JwtService          jwtService;
    private final RefreshTokenService refreshTokenService;
    private final TotpService         totpService;
    private final AuditLogService     auditLogService;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        AdminUser user = adminUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        if (!user.isActive()) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        if (user.isTotpEnabled()) {
            return AuthResponse.builder()
                    .requiresTwoFa(true)
                    .tempToken(jwtService.generateTempToken(user.getId()))
                    .expiresIn(300L)
                    .build();
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse verifyTwoFa(VerifyTwoFaRequest request) {
        String tempToken = request.getTempToken();

        if (!jwtService.isTempToken(tempToken)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        UUID userId = jwtService.extractUserId(tempToken);
        AdminUser user = adminUserRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));

        if (!user.isActive()) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        if (!totpService.verifyCode(user.getTotpSecret(), request.getOtpCode())) {
            throw new BusinessException(ErrorCode.INVALID_2FA_CODE);
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        UUID userId = refreshTokenService.getUserId(request.getRefreshToken())
                .orElseThrow(() -> new BusinessException(ErrorCode.TOKEN_INVALID));

        AdminUser user = adminUserRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));

        if (!user.isActive()) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        refreshTokenService.delete(request.getRefreshToken());
        return issueTokens(user);
    }

    public void logout(String refreshToken) {
        refreshTokenService.delete(refreshToken);
    }

    private AuthResponse issueTokens(AdminUser user) {
        user.setLastLoginAt(LocalDateTime.now());
        adminUserRepository.save(user);

        auditLogService.log(user.getId(), user.getEmail(),
                AuditEntityType.ADMIN_USER, user.getId(),
                AuditAction.LOGIN, "Admin logged in: " + user.getEmail());

        return AuthResponse.builder()
                .requiresTwoFa(false)
                .accessToken(jwtService.generateAccessToken(user))
                .refreshToken(refreshTokenService.create(user))
                .tokenType("Bearer")
                .expiresIn(900L)
                .build();
    }
}
