package com.payment.orchestration.risk.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.risk.entity.BlockedCountry;
import com.payment.orchestration.risk.entity.BlockedEmail;
import com.payment.orchestration.risk.entity.VelocityLimit;
import com.payment.orchestration.risk.enums.RiskDecision;
import com.payment.orchestration.risk.enums.VelocityDimension;
import com.payment.orchestration.risk.repository.BlockedCountryRepository;
import com.payment.orchestration.risk.repository.BlockedEmailRepository;
import com.payment.orchestration.risk.repository.VelocityLimitRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/risk")
@RequiredArgsConstructor
@Tag(name = "Risk Management", description = "Manage blocked emails, countries, and velocity limits")
public class RiskAdminController {

    private final BlockedEmailRepository   blockedEmailRepository;
    private final BlockedCountryRepository blockedCountryRepository;
    private final VelocityLimitRepository  velocityLimitRepository;

    // ── Blocked Emails ──────────────────────────────────────────────────────

    @PostMapping("/blocked-emails")
    @PreAuthorize("hasAuthority('RISK_RULE_UPDATE')")
    @Operation(summary = "Block an email address")
    public ApiResponse<BlockedEmail> blockEmail(
            @RequestBody BlockEmailRequest req,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(blockedEmailRepository.save(BlockedEmail.builder()
                .email(req.getEmail().toLowerCase())
                .shopId(req.getShopId())
                .reason(req.getReason())
                .createdBy(principal.getId())
                .build()));
    }

    @GetMapping("/blocked-emails")
    @PreAuthorize("hasAuthority('RISK_RULE_VIEW')")
    public ApiResponse<List<BlockedEmail>> listBlockedEmails() {
        return ApiResponse.success(blockedEmailRepository.findAll());
    }

    @DeleteMapping("/blocked-emails/{id}")
    @PreAuthorize("hasAuthority('RISK_RULE_UPDATE')")
    public ApiResponse<Void> unblockEmail(@PathVariable UUID id) {
        blockedEmailRepository.deleteById(id);
        return ApiResponse.success(null);
    }

    // ── Blocked Countries ───────────────────────────────────────────────────

    @PostMapping("/blocked-countries")
    @PreAuthorize("hasAuthority('RISK_RULE_UPDATE')")
    @Operation(summary = "Block a country (ISO 2-letter code)")
    public ApiResponse<BlockedCountry> blockCountry(
            @RequestBody BlockCountryRequest req,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(blockedCountryRepository.save(BlockedCountry.builder()
                .countryCode(req.getCountryCode().toUpperCase())
                .reason(req.getReason())
                .createdBy(principal.getId())
                .build()));
    }

    @GetMapping("/blocked-countries")
    @PreAuthorize("hasAuthority('RISK_RULE_VIEW')")
    public ApiResponse<List<BlockedCountry>> listBlockedCountries() {
        return ApiResponse.success(blockedCountryRepository.findAll());
    }

    @DeleteMapping("/blocked-countries/{id}")
    @PreAuthorize("hasAuthority('RISK_RULE_UPDATE')")
    public ApiResponse<Void> unblockCountry(@PathVariable UUID id) {
        blockedCountryRepository.deleteById(id);
        return ApiResponse.success(null);
    }

    // ── Velocity Limits ─────────────────────────────────────────────────────

    @PostMapping("/velocity-limits")
    @PreAuthorize("hasAuthority('RISK_RULE_UPDATE')")
    @Operation(summary = "Create a velocity limit rule")
    public ApiResponse<VelocityLimit> createVelocityLimit(@RequestBody VelocityLimitRequest req) {
        return ApiResponse.success(velocityLimitRepository.save(VelocityLimit.builder()
                .shopId(req.getShopId())
                .dimension(req.getDimension())
                .maxAttempts(req.getMaxAttempts())
                .windowMinutes(req.getWindowMinutes())
                .riskDecision(req.getRiskDecision() != null ? req.getRiskDecision() : RiskDecision.BLOCK)
                .isActive(true)
                .build()));
    }

    @GetMapping("/velocity-limits")
    @PreAuthorize("hasAuthority('RISK_RULE_VIEW')")
    public ApiResponse<List<VelocityLimit>> listVelocityLimits() {
        return ApiResponse.success(velocityLimitRepository.findAll());
    }

    @DeleteMapping("/velocity-limits/{id}")
    @PreAuthorize("hasAuthority('RISK_RULE_UPDATE')")
    public ApiResponse<Void> deleteVelocityLimit(@PathVariable UUID id) {
        velocityLimitRepository.deleteById(id);
        return ApiResponse.success(null);
    }

    // ── Request bodies ───────────────────────────────────────────────────────

    @Getter @Setter public static class BlockEmailRequest {
        private String email;
        private UUID   shopId;
        private String reason;
    }

    @Getter @Setter public static class BlockCountryRequest {
        private String countryCode;
        private String reason;
    }

    @Getter @Setter public static class VelocityLimitRequest {
        private UUID              shopId;
        private VelocityDimension dimension;
        private int               maxAttempts   = 10;
        private int               windowMinutes = 60;
        private RiskDecision      riskDecision;
    }
}
