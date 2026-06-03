package com.payment.orchestration.privacy.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class AnonymizeResponse {

    private UUID          paymentId;
    private boolean       anonymized;
    private LocalDateTime anonymizedAt;
    private String        message;
}
