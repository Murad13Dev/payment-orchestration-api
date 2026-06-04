package com.payment.orchestration.checkoutoption.controller;

import com.payment.orchestration.checkoutoption.dto.*;
import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import com.payment.orchestration.checkoutoption.service.CheckoutOptionService;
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
@RequestMapping("/admin/checkout-options")
@RequiredArgsConstructor
public class CheckoutOptionController {

    private final CheckoutOptionService checkoutOptionService;

    @PostMapping
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<CheckoutOptionResponse>> create(
            @Valid @RequestBody CreateCheckoutOptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(checkoutOptionService.create(request), "Checkout option created successfully"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<PageResponse<CheckoutOptionResponse>>> list(
            @RequestParam(required = false) UUID shopId,
            @RequestParam(required = false) CheckoutOptionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageUtils.of(page, size, Sort.by("sortOrder").ascending());
        return ResponseEntity.ok(ApiResponse.success(checkoutOptionService.list(shopId, status, pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<CheckoutOptionResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(checkoutOptionService.getById(id)));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<CheckoutOptionResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCheckoutOptionRequest request) {
        return ResponseEntity.ok(ApiResponse.success(checkoutOptionService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<CheckoutOptionResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody CheckoutOptionStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(checkoutOptionService.updateStatus(id, request)));
    }

    @PutMapping("/{id}/additional-fields")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<CheckoutOptionResponse>> updateAdditionalFields(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAdditionalFieldsRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                checkoutOptionService.updateAdditionalFields(id, request),
                "Additional fields updated successfully"
        ));
    }
}
