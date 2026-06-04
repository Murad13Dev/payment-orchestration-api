package com.payment.orchestration.release.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.release.checklist.ReleaseChecklist;
import com.payment.orchestration.release.checklist.ReleaseChecklistRegistry;
import com.payment.orchestration.release.service.FeatureFlagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.flywaydb.core.Flyway;
import org.springframework.boot.info.BuildProperties;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/admin/release")
@RequiredArgsConstructor
@Tag(name = "Release Management", description = "Version info, feature flags, and release process checklists")
public class ReleaseController {

    private final FeatureFlagService        featureFlagService;
    private final ReleaseChecklistRegistry  checklistRegistry;
    private final Flyway                    flyway;

    // BuildProperties is only available when build-info goal is configured
    private final org.springframework.beans.factory.ObjectProvider<BuildProperties> buildPropertiesProvider;

    // ── Version info ──────────────────────────────────────────────────────────

    @GetMapping("/info")
    @PreAuthorize("hasAuthority('COMPLIANCE_VIEW')")
    @Operation(summary = "Application version, build info, and DB migration status")
    public ApiResponse<Map<String, Object>> info() {
        var info = new java.util.LinkedHashMap<String, Object>();

        var build = buildPropertiesProvider.getIfAvailable();
        if (build != null) {
            info.put("version",   build.getVersion());
            info.put("artifact",  build.getArtifact());
            info.put("buildTime", build.getTime());
        } else {
            info.put("version",  "unknown — run mvn package to generate build-info");
        }

        var flywayInfo = flyway.info();
        info.put("dbMigrations", Map.of(
                "applied",  flywayInfo.applied().length,
                "pending",  flywayInfo.pending().length,
                "current",  flywayInfo.current() != null
                        ? flywayInfo.current().getVersion().getVersion() : "none"
        ));
        info.put("checkedAt", LocalDateTime.now().toString());
        return ApiResponse.success(info);
    }

    // ── Feature flags ─────────────────────────────────────────────────────────

    @GetMapping("/features")
    @PreAuthorize("hasAuthority('COMPLIANCE_VIEW')")
    @Operation(summary = "List all feature flags and their current state",
               description = "Shows config default + any DB overrides. overriddenInDb=true means a DB row exists.")
    public ApiResponse<Map<String, FeatureFlagService.FlagState>> features() {
        return ApiResponse.success(featureFlagService.getAllFlags());
    }

    @GetMapping("/features/{flagName}")
    @PreAuthorize("hasAuthority('COMPLIANCE_VIEW')")
    @Operation(summary = "Check if a specific feature flag is enabled")
    public ApiResponse<Boolean> isEnabled(@PathVariable String flagName) {
        return ApiResponse.success(featureFlagService.isEnabled(flagName));
    }

    @PatchMapping("/features/{flagName}")
    @PreAuthorize("hasAuthority('ADMIN_USER_MANAGE')")
    @Operation(
            summary = "Toggle a feature flag",
            description = "Creates or updates a DB override for the flag. SUPER_ADMIN only. Action is audited.")
    public ApiResponse<FeatureFlagService.FlagState> toggleFlag(
            @PathVariable String flagName,
            @RequestParam boolean enabled,
            @RequestParam(required = false) String description,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(
                featureFlagService.toggle(flagName, enabled, description, principal),
                "Feature flag '" + flagName + "' " + (enabled ? "ENABLED" : "DISABLED") + ".");
    }

    // ── Checklists ────────────────────────────────────────────────────────────

    @GetMapping("/checklists")
    @PreAuthorize("hasAuthority('COMPLIANCE_VIEW')")
    @Operation(summary = "List all release process checklists")
    public ApiResponse<Collection<ReleaseChecklist>> checklists() {
        return ApiResponse.success(checklistRegistry.all());
    }

    @GetMapping("/checklists/{id}")
    @PreAuthorize("hasAuthority('COMPLIANCE_VIEW')")
    @Operation(summary = "Get a specific release checklist by ID",
               description = "IDs: pre-release, db-migration, staging-validation, production-go-live, rollback, api-change")
    public ApiResponse<ReleaseChecklist> checklist(@PathVariable String id) {
        return ApiResponse.success(
                checklistRegistry.find(id)
                        .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                                "Checklist not found: " + id)));
    }
}
