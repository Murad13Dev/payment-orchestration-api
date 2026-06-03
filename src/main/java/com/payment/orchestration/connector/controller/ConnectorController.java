package com.payment.orchestration.connector.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.connector.dto.*;
import com.payment.orchestration.connector.enums.ConnectorStatus;
import com.payment.orchestration.connector.service.ConnectorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/connectors")
@RequiredArgsConstructor
public class ConnectorController {

    private final ConnectorService connectorService;

    @PostMapping
    public ResponseEntity<ApiResponse<ConnectorResponse>> create(@Valid @RequestBody CreateConnectorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(connectorService.create(request), "Connector created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ConnectorResponse>>> list(
            @RequestParam(required = false) UUID shopId,
            @RequestParam(required = false) ConnectorStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageRequest.of(page, size,
                Sort.by("priority").ascending().and(Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(connectorService.list(shopId, status, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConnectorResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(connectorService.getById(id)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ConnectorResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ConnectorStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(connectorService.updateStatus(id, request)));
    }

    @PutMapping("/{id}/filters")
    public ResponseEntity<ApiResponse<ConnectorResponse>> updateFilters(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateConnectorFiltersRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                connectorService.updateFilters(id, request),
                "Connector filters updated successfully"
        ));
    }
}
