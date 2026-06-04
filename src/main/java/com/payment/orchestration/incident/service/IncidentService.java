package com.payment.orchestration.incident.service;

import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.incident.dto.CreateIncidentRequest;
import com.payment.orchestration.incident.dto.IncidentResponse;
import com.payment.orchestration.incident.dto.ResolveIncidentRequest;
import com.payment.orchestration.incident.entity.Incident;
import com.payment.orchestration.incident.enums.IncidentSeverity;
import com.payment.orchestration.incident.enums.IncidentStatus;
import com.payment.orchestration.incident.enums.IncidentType;
import com.payment.orchestration.incident.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;

    @Transactional
    public IncidentResponse create(CreateIncidentRequest request, AdminPrincipal actor) {
        IncidentSeverity severity = request.severity() != null
                ? request.severity()
                : request.incidentType().getDefaultSeverity();

        Incident incident = Incident.builder()
                .incidentType(request.incidentType())
                .severity(severity)
                .title(request.title())
                .description(request.description())
                .status(IncidentStatus.OPEN)
                .runbookId(request.incidentType().getRunbookId())
                .createdByAdminId(actor.getId())
                .createdByEmail(actor.getEmail())
                .build();

        incidentRepository.save(incident);
        log.warn("Incident created: {} [{}] by {}", incident.getTitle(),
                incident.getSeverity(), actor.getEmail());
        return IncidentResponse.from(incident);
    }

    /** Used by background jobs to open incidents without an admin principal. */
    @Transactional
    public void openIfNotActive(IncidentType type, String title, String description) {
        boolean alreadyOpen = incidentRepository.existsByIncidentTypeAndStatusIn(
                type, List.of(IncidentStatus.OPEN, IncidentStatus.ACKNOWLEDGED));
        if (alreadyOpen) return;

        Incident incident = Incident.builder()
                .incidentType(type)
                .severity(type.getDefaultSeverity())
                .title(title)
                .description(description)
                .status(IncidentStatus.OPEN)
                .runbookId(type.getRunbookId())
                .createdByEmail("SYSTEM")
                .build();
        incidentRepository.save(incident);
        log.warn("Auto-incident opened: {} [{}]", title, type.getDefaultSeverity());
    }

    @Transactional
    public IncidentResponse acknowledge(UUID id, AdminPrincipal actor) {
        Incident incident = findOrThrow(id);
        if (incident.getStatus() != IncidentStatus.OPEN) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION,
                    "Can only acknowledge OPEN incidents. Current: " + incident.getStatus());
        }
        incident.setStatus(IncidentStatus.ACKNOWLEDGED);
        incident.setAcknowledgedAt(LocalDateTime.now());
        incident.setAcknowledgedBy(actor.getEmail());
        incidentRepository.save(incident);
        log.info("Incident acknowledged: {} by {}", id, actor.getEmail());
        return IncidentResponse.from(incident);
    }

    @Transactional
    public IncidentResponse resolve(UUID id, ResolveIncidentRequest request, AdminPrincipal actor) {
        Incident incident = findOrThrow(id);
        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION, "Incident already resolved.");
        }
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setResolvedAt(LocalDateTime.now());
        incident.setResolvedBy(actor.getEmail());
        incident.setResolutionNotes(request.resolutionNotes());
        incidentRepository.save(incident);
        log.info("Incident resolved: {} by {} — {}", id, actor.getEmail(), request.resolutionNotes());
        return IncidentResponse.from(incident);
    }

    public PageResponse<IncidentResponse> listOpen(Pageable pageable) {
        return PageResponse.from(
                incidentRepository.findByStatusInOrderByCreatedAtDesc(
                        List.of(IncidentStatus.OPEN, IncidentStatus.ACKNOWLEDGED), pageable)
                        .map(IncidentResponse::from));
    }

    public PageResponse<IncidentResponse> listAll(Pageable pageable) {
        return PageResponse.from(
                incidentRepository.findAllByOrderByCreatedAtDesc(pageable)
                        .map(IncidentResponse::from));
    }

    public IncidentResponse getById(UUID id) {
        return IncidentResponse.from(findOrThrow(id));
    }

    public long countOpen() {
        return incidentRepository.countByStatus(IncidentStatus.OPEN)
                + incidentRepository.countByStatus(IncidentStatus.ACKNOWLEDGED);
    }

    private Incident findOrThrow(UUID id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Incident not found: " + id));
    }
}
