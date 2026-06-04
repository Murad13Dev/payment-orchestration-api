package com.payment.orchestration.shop.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.shop.dto.*;
import com.payment.orchestration.shop.enums.ShopStatus;
import com.payment.orchestration.shop.service.ShopCheckoutSettingsService;
import com.payment.orchestration.shop.service.ShopProcessingSettingsService;
import com.payment.orchestration.shop.service.ShopService;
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
@RequestMapping("/admin/shops")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService                    shopService;
    private final ShopProcessingSettingsService  processingSettingsService;
    private final ShopCheckoutSettingsService    checkoutSettingsService;

    @PostMapping
    @PreAuthorize("hasAuthority('MERCHANT_CREATE')")
    public ResponseEntity<ApiResponse<ShopResponse>> create(@Valid @RequestBody CreateShopRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(shopService.create(request), "Shop created successfully"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<PageResponse<ShopResponse>>> list(
            @RequestParam(required = false) UUID merchantId,
            @RequestParam(required = false) ShopStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageUtils.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(ApiResponse.success(shopService.list(merchantId, status, search, pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<ShopResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(shopService.getById(id)));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<ShopResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateShopRequest request) {
        return ResponseEntity.ok(ApiResponse.success(shopService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<ShopResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ShopStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(shopService.updateStatus(id, request)));
    }

    @PostMapping("/{id}/signing-key/regenerate")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<ShopResponse>> regenerateSigningKey(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                shopService.regenerateSigningKey(id),
                "Signing key regenerated — store it now, it will not be shown again"
        ));
    }

    // ── Processing Settings ──────────────────────────────────────────────────

    @GetMapping("/{id}/processing-settings")
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<ProcessingSettingsResponse>> getProcessingSettings(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(processingSettingsService.getByShopId(id)));
    }

    @PatchMapping("/{id}/processing-settings")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<ProcessingSettingsResponse>> updateProcessingSettings(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProcessingSettingsRequest request) {
        return ResponseEntity.ok(ApiResponse.success(processingSettingsService.update(id, request)));
    }

    // ── Checkout Settings ────────────────────────────────────────────────────

    @GetMapping("/{id}/checkout-settings")
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<CheckoutSettingsResponse>> getCheckoutSettings(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(checkoutSettingsService.getByShopId(id)));
    }

    @PatchMapping("/{id}/checkout-settings")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<CheckoutSettingsResponse>> updateCheckoutSettings(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCheckoutSettingsRequest request) {
        return ResponseEntity.ok(ApiResponse.success(checkoutSettingsService.update(id, request)));
    }
}
