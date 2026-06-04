package com.payment.orchestration.dispute.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.dispute.dto.CreateDisputeRequest;
import com.payment.orchestration.dispute.dto.DisputeResponse;
import com.payment.orchestration.dispute.entity.DisputeEvent;
import com.payment.orchestration.dispute.enums.DisputeStatus;
import com.payment.orchestration.dispute.service.DisputeService;
import com.payment.orchestration.storage.dto.FileUploadResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/disputes")
@RequiredArgsConstructor
@Tag(name = "Disputes / Chargebacks", description = "Manage payment chargebacks and dispute evidence")
public class DisputeController {

    private final DisputeService disputeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('DISPUTE_UPDATE')")
    @Operation(summary = "Open a new dispute for a payment")
    public ApiResponse<DisputeResponse> create(
            @Valid @RequestBody CreateDisputeRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(disputeService.create(request, principal.getId()));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('DISPUTE_VIEW')")
    @Operation(summary = "List disputes with optional status/shop filter")
    public ApiResponse<PageResponse<DisputeResponse>> list(
            @RequestParam(required = false) DisputeStatus status,
            @RequestParam(required = false) UUID shopId,
            Pageable pageable) {
        return ApiResponse.success(disputeService.list(status, shopId, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('DISPUTE_VIEW')")
    public ApiResponse<DisputeResponse> getById(@PathVariable UUID id) {
        return ApiResponse.success(disputeService.getById(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('DISPUTE_UPDATE')")
    @Operation(summary = "Update dispute status (OPEN → EVIDENCE_REQUIRED → UNDER_REVIEW → WON/LOST/CLOSED)")
    public ApiResponse<DisputeResponse> updateStatus(
            @PathVariable UUID id,
            @RequestBody UpdateStatusRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(
                disputeService.updateStatus(id, request.getStatus(), request.getNotes(), principal.getId()));
    }

    @PostMapping("/{id}/evidence")
    @PreAuthorize("hasAuthority('DISPUTE_UPDATE')")
    @Operation(summary = "Upload evidence file for a dispute")
    public ApiResponse<FileUploadResponse> addEvidence(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String description,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(disputeService.addEvidence(id, file, description, principal.getId()));
    }

    @GetMapping("/{id}/evidence")
    @PreAuthorize("hasAuthority('DISPUTE_VIEW')")
    @Operation(summary = "List evidence files for a dispute")
    public ApiResponse<List<FileUploadResponse>> listEvidence(@PathVariable UUID id) {
        return ApiResponse.success(disputeService.listEvidence(id));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAuthority('DISPUTE_VIEW')")
    @Operation(summary = "Get dispute event history")
    public ApiResponse<List<DisputeEvent>> getHistory(@PathVariable UUID id) {
        return ApiResponse.success(disputeService.getHistory(id));
    }

    @Getter @Setter
    public static class UpdateStatusRequest {
        private DisputeStatus status;
        private String        notes;
    }
}
