package com.payment.orchestration.provider.controller;

import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.common.dto.StatusUpdateRequest;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.provider.dto.CreateProviderRequest;
import com.payment.orchestration.provider.dto.ProviderResponse;
import com.payment.orchestration.provider.enums.ProviderType;
import com.payment.orchestration.provider.service.ProviderService;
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
@RequestMapping("/admin/providers")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderService providerService;

    @PostMapping
    @PreAuthorize("hasAuthority('PROVIDER_CREATE')")
    public ResponseEntity<ApiResponse<ProviderResponse>> create(@Valid @RequestBody CreateProviderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(providerService.create(request), "Provider created successfully"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROVIDER_VIEW')")
    public ResponseEntity<ApiResponse<PageResponse<ProviderResponse>>> list(
            @RequestParam(required = false) BusinessEntityStatus status,
            @RequestParam(required = false) ProviderType type,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageUtils.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(ApiResponse.success(providerService.list(status, type, search, pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PROVIDER_VIEW')")
    public ResponseEntity<ApiResponse<ProviderResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(providerService.getById(id)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('PROVIDER_UPDATE')")
    public ResponseEntity<ApiResponse<ProviderResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(providerService.updateStatus(id, request)));
    }
}
