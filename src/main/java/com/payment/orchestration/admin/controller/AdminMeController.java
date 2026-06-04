package com.payment.orchestration.admin.controller;

import com.payment.orchestration.admin.enums.AdminRole;
import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/me")
@RequiredArgsConstructor
@Tag(name = "Admin Me", description = "Current admin profile and permissions (used by frontend for menu rendering)")
public class AdminMeController {

    @GetMapping
    @Operation(summary = "Get current admin profile with permissions")
    public ApiResponse<MeResponse> me(@AuthenticationPrincipal AdminPrincipal principal) {
        AdminRole role = AdminRole.valueOf(principal.getRole());
        Set<String> permissions = role.getPermissions().stream()
                .map(Enum::name)
                .collect(Collectors.toSet());
        return ApiResponse.success(new MeResponse(principal.getId(), principal.getEmail(), role.name(), permissions));
    }

    public record MeResponse(UUID id, String email, String role, Set<String> permissions) {}
}
