package com.payment.orchestration.terminal.dto;

import com.payment.orchestration.terminal.enums.PspTerminalStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TerminalStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private PspTerminalStatus status;
}
