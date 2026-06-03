package com.payment.orchestration.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProviderSuccessRateRow {
    private String providerCode;
    private Long   totalAttempts;
    private Long   succeeded;
    private Long   failed;
    private Long   declined;
    private Double successRatePct;

    public String[] toCsvRow() {
        return new String[]{providerCode,
                String.valueOf(totalAttempts), String.valueOf(succeeded),
                String.valueOf(failed), String.valueOf(declined),
                String.format("%.2f", successRatePct)};
    }

    public static String[] csvHeader() {
        return new String[]{"provider_code", "total_attempts", "succeeded",
                "failed", "declined", "success_rate_pct"};
    }
}
