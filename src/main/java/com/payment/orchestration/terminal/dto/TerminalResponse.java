package com.payment.orchestration.terminal.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.payment.orchestration.terminal.entity.PspTerminal;
import com.payment.orchestration.terminal.enums.PspTerminalStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TerminalResponse {

    private UUID              id;
    private UUID              providerId;
    private String            providerName;
    private String            providerBrand;
    private String            name;
    private PspTerminalStatus status;

    // Returned on create and detail — null on list to avoid exposing secrets
    private Map<String, Object> credentials;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TerminalResponse from(PspTerminal terminal, boolean includeCredentials) {
        var be = terminal.getProvider().getBusinessEntity();
        return TerminalResponse.builder()
                .id(terminal.getId())
                .providerId(terminal.getProvider().getId())
                .providerName(be.getName())
                .providerBrand(terminal.getProviderBrand())
                .name(terminal.getName())
                .status(terminal.getStatus())
                .credentials(includeCredentials ? terminal.getCredentials() : null)
                .createdAt(terminal.getCreatedAt())
                .updatedAt(terminal.getUpdatedAt())
                .build();
    }
}
