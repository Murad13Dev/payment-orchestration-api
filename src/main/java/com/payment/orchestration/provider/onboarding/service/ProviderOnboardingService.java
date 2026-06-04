package com.payment.orchestration.provider.onboarding.service;

import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.common.dto.StatusUpdateRequest;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.provider.dto.ProviderResponse;
import com.payment.orchestration.provider.onboarding.dto.ChecklistItemResponse;
import com.payment.orchestration.provider.onboarding.dto.ChecklistSummaryResponse;
import com.payment.orchestration.provider.onboarding.dto.UpdateChecklistItemRequest;
import com.payment.orchestration.provider.onboarding.entity.ProviderChecklist;
import com.payment.orchestration.provider.onboarding.enums.ProviderChecklistItem;
import com.payment.orchestration.provider.onboarding.enums.ProviderChecklistStatus;
import com.payment.orchestration.provider.onboarding.repository.ProviderChecklistRepository;
import com.payment.orchestration.provider.service.ProviderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProviderOnboardingService {

    private final ProviderChecklistRepository checklistRepository;
    private final ProviderService             providerService;
    private final AuditLogService             auditLogService;

    /** Called when a provider is created — initialises all checklist items as NOT_CHECKED. */
    @Transactional
    public void initChecklist(UUID providerId) {
        if (checklistRepository.existsByProviderId(providerId)) return;

        List<ProviderChecklist> items = Arrays.stream(ProviderChecklistItem.values())
                .map(item -> ProviderChecklist.builder()
                        .providerId(providerId)
                        .checklistItem(item)
                        .status(ProviderChecklistStatus.NOT_CHECKED)
                        .build())
                .toList();

        checklistRepository.saveAll(items);
        log.info("Checklist initialized for provider {}: {} items", providerId, items.size());
    }

    @Transactional
    public ChecklistItemResponse updateItem(UUID providerId,
                                             ProviderChecklistItem item,
                                             UpdateChecklistItemRequest request,
                                             AdminPrincipal actor) {
        ProviderChecklist checklist = checklistRepository
                .findByProviderIdAndChecklistItem(providerId, item)
                .orElseGet(() -> {
                    var c = ProviderChecklist.builder()
                            .providerId(providerId)
                            .checklistItem(item)
                            .build();
                    return checklistRepository.save(c);
                });

        checklist.setStatus(request.status());
        checklist.setNotes(request.notes());
        checklist.setCheckedAt(LocalDateTime.now());
        checklist.setCheckedBy(actor.getEmail());
        checklistRepository.save(checklist);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.PROVIDER, providerId,
                AuditAction.UPDATE,
                "Checklist item " + item + " → " + request.status()
                        + (request.notes() != null ? ". Notes: " + request.notes() : ""));

        return ChecklistItemResponse.from(checklist);
    }

    @Transactional(readOnly = true)
    public ChecklistSummaryResponse getSummary(UUID providerId) {
        List<ProviderChecklist> items = checklistRepository
                .findByProviderIdOrderByChecklistItemAsc(providerId);

        if (items.isEmpty()) {
            initChecklist(providerId);
            items = checklistRepository.findByProviderIdOrderByChecklistItemAsc(providerId);
        }

        List<String> blockers = items.stream()
                .filter(c -> c.getChecklistItem().isRequired())
                .filter(c -> c.getStatus() != ProviderChecklistStatus.PASSED
                        && c.getStatus() != ProviderChecklistStatus.NA)
                .map(c -> c.getChecklistItem().name() + ": " + c.getChecklistItem().getDescription())
                .collect(Collectors.toList());

        long passed     = items.stream().filter(c -> c.getStatus() == ProviderChecklistStatus.PASSED).count();
        long failed     = items.stream().filter(c -> c.getStatus() == ProviderChecklistStatus.FAILED).count();
        long notChecked = items.stream().filter(c -> c.getStatus() == ProviderChecklistStatus.NOT_CHECKED).count();
        long na         = items.stream().filter(c -> c.getStatus() == ProviderChecklistStatus.NA).count();

        return new ChecklistSummaryResponse(
                providerId,
                blockers.isEmpty(),
                items.size(),
                (int) passed, (int) failed, (int) notChecked, (int) na,
                blockers,
                items.stream().map(ChecklistItemResponse::from).toList()
        );
    }

    /** Validates checklist and activates the provider for production. */
    @Transactional
    public ProviderResponse goLive(UUID providerId, AdminPrincipal actor) {
        ChecklistSummaryResponse summary = getSummary(providerId);

        if (!summary.readyForProduction()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Provider cannot go live — " + summary.blockers().size()
                            + " required checklist item(s) incomplete: "
                            + String.join("; ", summary.blockers()));
        }

        StatusUpdateRequest activate = new StatusUpdateRequest();
        activate.setStatus(BusinessEntityStatus.ACTIVE);
        ProviderResponse response = providerService.updateStatus(providerId, activate);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.PROVIDER, providerId,
                AuditAction.STATUS_CHANGED,
                "Provider activated for production after checklist completion by " + actor.getEmail());

        log.info("Provider {} activated for production by {}", providerId, actor.getEmail());
        return response;
    }
}
