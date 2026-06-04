package com.payment.orchestration.incident.controller;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.common.util.PageUtils;
import com.payment.orchestration.incident.dto.CreateIncidentRequest;
import com.payment.orchestration.incident.dto.IncidentResponse;
import com.payment.orchestration.incident.dto.ResolveIncidentRequest;
import com.payment.orchestration.incident.runbook.RunbookEntry;
import com.payment.orchestration.incident.runbook.RunbookRegistry;
import com.payment.orchestration.incident.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.UUID;

@RestController
@RequestMapping("/admin/incidents")
@RequiredArgsConstructor
@Tag(name = "Incident Management", description = "Track and respond to operational incidents with SEV1-4 severity levels and linked runbooks")
public class IncidentController {

    private final IncidentService  incidentService;
    private final RunbookRegistry  runbookRegistry;

    // ── Incidents ─────────────────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(summary = "List open and acknowledged incidents",
               description = "Returns active incidents (OPEN + ACKNOWLEDGED). Add ?all=true to include resolved.")
    public ApiResponse<PageResponse<IncidentResponse>> list(
            @RequestParam(defaultValue = "false") boolean all,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageable = PageUtils.of(page, size, Sort.by("createdAt").descending());
        return ApiResponse.success(all
                ? incidentService.listAll(pageable)
                : incidentService.listOpen(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(summary = "Get incident detail")
    public ApiResponse<IncidentResponse> getById(@PathVariable UUID id) {
        return ApiResponse.success(incidentService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PAYMENT_MANAGE')")
    @Operation(summary = "Create a new incident",
               description = "Open an incident manually. Severity defaults to the incident type's default if not provided.")
    public ApiResponse<IncidentResponse> create(
            @Valid @RequestBody CreateIncidentRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(incidentService.create(request, principal),
                "Incident opened. See runbook for response steps.");
    }

    @PatchMapping("/{id}/acknowledge")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(summary = "Acknowledge an open incident",
               description = "Acknowledges that the incident is known and being worked on.")
    public ApiResponse<IncidentResponse> acknowledge(
            @PathVariable UUID id,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(incidentService.acknowledge(id, principal));
    }

    @PatchMapping("/{id}/resolve")
    @PreAuthorize("hasAuthority('PAYMENT_MANAGE')")
    @Operation(summary = "Resolve an incident",
               description = "Marks the incident as resolved. Resolution notes are mandatory.")
    public ApiResponse<IncidentResponse> resolve(
            @PathVariable UUID id,
            @Valid @RequestBody ResolveIncidentRequest request,
            @AuthenticationPrincipal AdminPrincipal principal) {
        return ApiResponse.success(incidentService.resolve(id, request, principal));
    }

    // ── Runbooks ──────────────────────────────────────────────────────────────

    @GetMapping("/runbooks")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(summary = "List all operational runbooks",
               description = "Returns the in-memory runbook registry with steps for each incident type.")
    public ApiResponse<Collection<RunbookEntry>> runbooks() {
        return ApiResponse.success(runbookRegistry.all());
    }

    @GetMapping("/runbooks/{id}")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    @Operation(summary = "Get a specific runbook by ID")
    public ApiResponse<RunbookEntry> runbook(@PathVariable String id) {
        return ApiResponse.success(
                runbookRegistry.find(id)
                        .orElseThrow(() -> new com.payment.orchestration.common.exception.BusinessException(
                                com.payment.orchestration.common.exception.ErrorCode.RESOURCE_NOT_FOUND,
                                "Runbook not found: " + id)));
    }
}
