package com.payment.orchestration.terminal.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.terminal.dto.CreateTerminalRequest;
import com.payment.orchestration.terminal.dto.TerminalResponse;
import com.payment.orchestration.terminal.dto.TerminalStatusUpdateRequest;
import com.payment.orchestration.terminal.enums.PspTerminalStatus;
import com.payment.orchestration.terminal.service.PspTerminalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/terminals")
@RequiredArgsConstructor
public class PspTerminalController {

    private final PspTerminalService pspTerminalService;

    @PostMapping
    public ResponseEntity<ApiResponse<TerminalResponse>> create(@Valid @RequestBody CreateTerminalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(pspTerminalService.create(request), "Terminal created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<TerminalResponse>>> list(
            @RequestParam(required = false) UUID providerId,
            @RequestParam(required = false) PspTerminalStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(ApiResponse.success(
                pspTerminalService.list(providerId, status, search, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TerminalResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(pspTerminalService.getById(id)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TerminalResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody TerminalStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(pspTerminalService.updateStatus(id, request)));
    }
}
