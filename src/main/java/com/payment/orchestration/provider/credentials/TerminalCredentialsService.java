package com.payment.orchestration.provider.credentials;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.provider.adapter.ProviderCredentials;
import com.payment.orchestration.provider.credentials.dto.CreateTerminalCredentialsRequest;
import com.payment.orchestration.provider.credentials.dto.TerminalCredentialsResponse;
import com.payment.orchestration.terminal.repository.PspTerminalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TerminalCredentialsService {

    private static final TypeReference<Map<String, String>> MAP_TYPE = new TypeReference<>() {};

    private final TerminalCredentialsRepository repository;
    private final PspTerminalRepository         terminalRepository;
    private final EncryptionService             encryptionService;
    private final AuditLogService               auditLogService;
    private final ObjectMapper                  objectMapper;

    @Transactional
    public TerminalCredentialsResponse create(UUID terminalId, CreateTerminalCredentialsRequest request) {
        var terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TERMINAL_NOT_FOUND));

        repository.findActive(terminalId, request.getEnvironment()).ifPresent(existing -> {
            throw new BusinessException(ErrorCode.DUPLICATE_ENTRY,
                    "Active credentials for this environment already exist. Use rotate instead.");
        });

        var creds = TerminalCredentials.builder()
                .terminal(terminal)
                .environment(request.getEnvironment())
                .encryptedConfig(encrypt(request.getConfig()))
                .status(CredentialStatus.ACTIVE)
                .build();

        var saved = repository.save(creds);
        auditLogService.log(AuditEntityType.TERMINAL_CREDENTIALS, terminalId, AuditAction.UPDATE,
                "Credentials created for environment: " + request.getEnvironment());
        return TerminalCredentialsResponse.from(saved);
    }

    @Transactional
    public TerminalCredentialsResponse rotate(UUID terminalId, CreateTerminalCredentialsRequest request) {
        var terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TERMINAL_NOT_FOUND));

        repository.findActive(terminalId, request.getEnvironment()).ifPresent(old -> {
            old.setStatus(CredentialStatus.ROTATED);
            old.setRotatedAt(LocalDateTime.now());
            repository.save(old);
        });

        var newCreds = TerminalCredentials.builder()
                .terminal(terminal)
                .environment(request.getEnvironment())
                .encryptedConfig(encrypt(request.getConfig()))
                .status(CredentialStatus.ACTIVE)
                .build();

        var saved = repository.save(newCreds);
        auditLogService.log(AuditEntityType.TERMINAL_CREDENTIALS, terminalId, AuditAction.UPDATE,
                "Credentials rotated for environment: " + request.getEnvironment());
        return TerminalCredentialsResponse.from(saved);
    }

    @Transactional
    public TerminalCredentialsResponse disable(UUID credentialId) {
        var creds = repository.findById(credentialId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TERMINAL_CREDENTIALS_NOT_FOUND));
        creds.setStatus(CredentialStatus.DISABLED);
        return TerminalCredentialsResponse.from(repository.save(creds));
    }

    @Transactional(readOnly = true)
    public List<TerminalCredentialsResponse> listByTerminal(UUID terminalId) {
        return repository.findByTerminalIdOrderByCreatedAtDesc(terminalId)
                .stream()
                .map(TerminalCredentialsResponse::from)
                .toList();
    }

    /**
     * Called by CascadeService before invoking a provider adapter.
     * Returns decrypted credentials ready for adapter use.
     */
    @Transactional(readOnly = true)
    public ProviderCredentials getActiveForAdapter(UUID terminalId, CredentialEnvironment environment) {
        var creds = repository.findActive(terminalId, environment)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.TERMINAL_CREDENTIALS_NOT_FOUND,
                        "No active credentials for terminal " + terminalId + " in " + environment));
        return new ProviderCredentials(environment.name(), decrypt(creds.getEncryptedConfig()));
    }

    // -------------------------------------------------------------------------

    private String encrypt(Map<String, String> config) {
        try {
            return encryptionService.encrypt(objectMapper.writeValueAsString(config));
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt credentials", e);
        }
    }

    private Map<String, String> decrypt(String encryptedConfig) {
        try {
            return objectMapper.readValue(encryptionService.decrypt(encryptedConfig), MAP_TYPE);
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt credentials", e);
        }
    }
}
