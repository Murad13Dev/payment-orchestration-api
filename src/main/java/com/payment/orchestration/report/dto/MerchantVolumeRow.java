package com.payment.orchestration.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class MerchantVolumeRow {
    private UUID   shopId;
    private String shopName;
    private String currency;
    private Long   paymentCount;
    private Long   succeededCount;
    private Long   totalSucceededAmount;
    private Double successRatePct;

    public String[] toCsvRow() {
        return new String[]{shopId.toString(), shopName, currency,
                String.valueOf(paymentCount), String.valueOf(succeededCount),
                String.valueOf(totalSucceededAmount),
                String.format("%.2f", successRatePct)};
    }

    public static String[] csvHeader() {
        return new String[]{"shop_id", "shop_name", "currency", "payment_count",
                "succeeded_count", "total_succeeded_amount", "success_rate_pct"};
    }
}
