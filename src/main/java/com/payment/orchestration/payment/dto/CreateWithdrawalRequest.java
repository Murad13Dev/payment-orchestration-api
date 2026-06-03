package com.payment.orchestration.payment.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class CreateWithdrawalRequest {

    @NotBlank
    @Size(max = 255)
    private String merchantWithdrawalId;

    @NotNull
    @Positive
    private Long amount;

    @NotBlank
    @Size(min = 3, max = 3)
    @Pattern(regexp = "[A-Z]{3}", message = "Currency must be a 3-letter ISO 4217 code in uppercase")
    private String currency;

    @Size(max = 500)
    private String description;

    @Size(max = 255)
    private String beneficiaryName;

    @Size(max = 500)
    private String beneficiaryAccount;

    @Size(max = 1000)
    private String webhookUrl;

    @Size(max = 100)
    private String routingGroup;

    private Map<String, Object> metadata;
}
