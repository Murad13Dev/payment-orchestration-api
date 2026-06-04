package com.payment.orchestration.apikey.controller;

import com.payment.orchestration.apikey.dto.ApiKeyResponse;
import com.payment.orchestration.apikey.dto.ApiKeyStatusUpdateRequest;
import com.payment.orchestration.apikey.dto.CreateApiKeyRequest;
import com.payment.orchestration.apikey.enums.ApiKeyStatus;
import com.payment.orchestration.apikey.service.ApiKeyService;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import com.payment.orchestration.common.util.PageUtils;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<ApiKeyResponse>> create(@Valid @RequestBody CreateApiKeyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        apiKeyService.create(request),
                        "API key created — store the secret now, it will not be shown again"
                ));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<PageResponse<ApiKeyResponse>>> list(
            @RequestParam(required = false) UUID shopId,
            @RequestParam(required = false) ApiKeyStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageUtils.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(ApiResponse.success(apiKeyService.list(shopId, status, pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<ApiKeyResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(apiKeyService.getById(id)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<ApiKeyResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ApiKeyStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(apiKeyService.updateStatus(id, request)));
    }
}
