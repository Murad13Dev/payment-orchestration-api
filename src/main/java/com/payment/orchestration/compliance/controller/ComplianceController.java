package com.payment.orchestration.compliance.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.compliance.dto.ComplianceStatusResponse;
import com.payment.orchestration.compliance.service.ComplianceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/compliance")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('COMPLIANCE_VIEW')")
@Tag(name = "Compliance", description = "Security and PCI compliance status checks")
public class ComplianceController {

    private final ComplianceService complianceService;

    @GetMapping("/status")
    @Operation(summary = "Run compliance checks",
               description = "Verifies security configuration, PCI scope, encryption keys, and data protection settings")
    public ApiResponse<ComplianceStatusResponse> status() {
        return ApiResponse.success(complianceService.check());
    }
}
