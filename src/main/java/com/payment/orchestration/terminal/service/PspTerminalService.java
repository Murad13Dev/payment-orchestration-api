package com.payment.orchestration.terminal.service;

import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.provider.entity.Provider;
import com.payment.orchestration.provider.repository.ProviderRepository;
import com.payment.orchestration.terminal.dto.CreateTerminalRequest;
import com.payment.orchestration.terminal.dto.TerminalResponse;
import com.payment.orchestration.terminal.dto.TerminalStatusUpdateRequest;
import com.payment.orchestration.terminal.entity.PspTerminal;
import com.payment.orchestration.terminal.enums.PspTerminalStatus;
import com.payment.orchestration.terminal.repository.PspTerminalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PspTerminalService {

    private final PspTerminalRepository pspTerminalRepository;
    private final ProviderRepository    providerRepository;
    private final AuditLogService       auditLogService;

    @Transactional
    public TerminalResponse create(CreateTerminalRequest request) {
        Provider provider = providerRepository.findById(request.getProviderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PROVIDER_NOT_FOUND));

        PspTerminal terminal = PspTerminal.builder()
                .provider(provider)
                .name(request.getName())
                .description(request.getDescription())
                .credentials(request.getCredentials() != null ? request.getCredentials() : Collections.emptyMap())
                .status(PspTerminalStatus.ACTIVE)
                .build();

        TerminalResponse response = TerminalResponse.from(pspTerminalRepository.save(terminal), true);
        auditLogService.log(AuditEntityType.PSP_TERMINAL, terminal.getId(),
                AuditAction.CREATE, "Terminal created: " + request.getName());
        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<TerminalResponse> list(UUID providerId, PspTerminalStatus status,
                                               String search, Pageable pageable) {
        String pattern = "%" + (search != null ? search.toLowerCase() : "") + "%";
        var page = providerId != null
                ? pspTerminalRepository.findAllByProviderWithFilters(providerId, status, pattern, pageable)
                : pspTerminalRepository.findAllWithFilters(status, pattern, pageable);
        return PageResponse.from(page.map(t -> TerminalResponse.from(t, false)));
    }

    @Transactional(readOnly = true)
    public TerminalResponse getById(UUID id) {
        return TerminalResponse.from(findOrThrow(id), true);
    }

    @Transactional
    public TerminalResponse updateStatus(UUID id, TerminalStatusUpdateRequest request) {
        PspTerminal terminal = findOrThrow(id);
        terminal.setStatus(request.getStatus());
        TerminalResponse response = TerminalResponse.from(pspTerminalRepository.save(terminal), false);
        auditLogService.log(AuditEntityType.PSP_TERMINAL, id,
                AuditAction.STATUS_CHANGED, "Terminal status changed to: " + request.getStatus());
        return response;
    }

    private PspTerminal findOrThrow(UUID id) {
        return pspTerminalRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TERMINAL_NOT_FOUND));
    }
}
