package com.payment.orchestration.shop.dto;

import lombok.Data;

@Data
public class UpdateProcessingSettingsRequest {
    private boolean acceptCardData;
    private boolean terminalViaApi;
    private boolean terminalAmountViaApi;
}
