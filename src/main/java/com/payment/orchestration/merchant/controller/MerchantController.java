package com.payment.orchestration.merchant.controller;

import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.common.dto.StatusUpdateRequest;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.merchant.dto.CreateMerchantRequest;
import com.payment.orchestration.merchant.dto.MerchantResponse;
import com.payment.orchestration.merchant.service.MerchantService;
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
@RequestMapping("/admin/merchants")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    @PostMapping
    @PreAuthorize("hasAuthority('MERCHANT_CREATE')")
    public ResponseEntity<ApiResponse<MerchantResponse>> create(@Valid @RequestBody CreateMerchantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(merchantService.create(request), "Merchant created successfully"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<PageResponse<MerchantResponse>>> list(
            @RequestParam(required = false) BusinessEntityStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageUtils.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(ApiResponse.success(merchantService.list(status, search, pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<MerchantResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(merchantService.getById(id)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<MerchantResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(merchantService.updateStatus(id, request)));
    }
}
