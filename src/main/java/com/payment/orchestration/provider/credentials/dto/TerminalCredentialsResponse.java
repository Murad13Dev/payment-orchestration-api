package com.payment.orchestration.provider.credentials.dto;

import com.payment.orchestration.provider.credentials.CredentialEnvironment;
import com.payment.orchestration.provider.credentials.CredentialStatus;
import com.payment.orchestration.provider.credentials.TerminalCredentials;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class TerminalCredentialsResponse {

    private UUID                  id;
    private UUID                  terminalId;
    private CredentialEnvironment environment;
    private CredentialStatus      status;
    private LocalDateTime         rotatedAt;
    private LocalDateTime         createdAt;
    // encryptedConfig is intentionally never exposed

    public static TerminalCredentialsResponse from(TerminalCredentials c) {
        return TerminalCredentialsResponse.builder()
                .id(c.getId())
                .terminalId(c.getTerminal().getId())
                .environment(c.getEnvironment())
                .status(c.getStatus())
                .rotatedAt(c.getRotatedAt())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
