package com.payment.orchestration.provider.credentials;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.provider.credentials.dto.CreateTerminalCredentialsRequest;
import com.payment.orchestration.provider.credentials.dto.TerminalCredentialsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Terminal Credentials", description = "Manage encrypted provider credentials per terminal")
public class TerminalCredentialsController {

    private final TerminalCredentialsService service;

    @PostMapping("/terminals/{terminalId}/credentials")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create credentials for a terminal environment")
    public ApiResponse<TerminalCredentialsResponse> create(
            @PathVariable UUID terminalId,
            @Valid @RequestBody CreateTerminalCredentialsRequest request) {
        return ApiResponse.success(service.create(terminalId, request));
    }

    @PostMapping("/terminals/{terminalId}/credentials/rotate")
    @Operation(summary = "Rotate credentials — marks old as ROTATED, creates new ACTIVE")
    public ApiResponse<TerminalCredentialsResponse> rotate(
            @PathVariable UUID terminalId,
            @Valid @RequestBody CreateTerminalCredentialsRequest request) {
        return ApiResponse.success(service.rotate(terminalId, request));
    }

    @GetMapping("/terminals/{terminalId}/credentials")
    @Operation(summary = "List all credential records for a terminal (config not exposed)")
    public ApiResponse<List<TerminalCredentialsResponse>> list(@PathVariable UUID terminalId) {
        return ApiResponse.success(service.listByTerminal(terminalId));
    }

    @PatchMapping("/credentials/{id}/disable")
    @Operation(summary = "Disable a credential record")
    public ApiResponse<TerminalCredentialsResponse> disable(@PathVariable UUID id) {
        return ApiResponse.success(service.disable(id));
    }
}
