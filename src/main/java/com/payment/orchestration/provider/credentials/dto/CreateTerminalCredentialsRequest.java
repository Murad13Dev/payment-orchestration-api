package com.payment.orchestration.provider.credentials.dto;

import com.payment.orchestration.provider.credentials.CredentialEnvironment;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class CreateTerminalCredentialsRequest {

    @NotNull
    private CredentialEnvironment environment;

    @NotNull
    @NotEmpty
    private Map<String, String> config;
}
