package com.payment.orchestration.businessentity.controller;

import com.payment.orchestration.businessentity.dto.BusinessEntityResponse;
import com.payment.orchestration.businessentity.dto.CreateBusinessEntityRequest;
import com.payment.orchestration.businessentity.dto.UpdateBusinessEntityRequest;
import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.businessentity.enums.EntityType;
import com.payment.orchestration.businessentity.service.BusinessEntityService;
import com.payment.orchestration.common.dto.StatusUpdateRequest;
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
@RequestMapping("/admin/business-entities")
@RequiredArgsConstructor
public class BusinessEntityController {

    private final BusinessEntityService businessEntityService;

    @PostMapping
    @PreAuthorize("hasAuthority('MERCHANT_CREATE')")
    public ResponseEntity<ApiResponse<BusinessEntityResponse>> create(
            @Valid @RequestBody CreateBusinessEntityRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(businessEntityService.create(request),
                        request.getEntityType() + " created successfully"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<PageResponse<BusinessEntityResponse>>> list(
            @RequestParam(required = false) EntityType entityType,
            @RequestParam(required = false) BusinessEntityStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageUtils.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(ApiResponse.success(
                businessEntityService.list(entityType, status, search, pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MERCHANT_VIEW')")
    public ResponseEntity<ApiResponse<BusinessEntityResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(businessEntityService.getById(id)));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<BusinessEntityResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateBusinessEntityRequest request) {
        return ResponseEntity.ok(ApiResponse.success(businessEntityService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('MERCHANT_UPDATE')")
    public ResponseEntity<ApiResponse<BusinessEntityResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(businessEntityService.updateStatus(id, request)));
    }
}
