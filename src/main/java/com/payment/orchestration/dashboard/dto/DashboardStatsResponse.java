package com.payment.orchestration.dashboard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DashboardStatsResponse {

    private Counters            counters;
    private List<MerchantRow>   topMerchants;
    private List<TerminalRow>   terminalHealth;
    private List<ActivityRow>   recentActivity;
    private List<ChartPoint>    activityChart;

    @Getter
    @Builder
    public static class Counters {
        private long merchants;
        private long providers;
        private long terminals;
        private long shops;
        private long connectors;
    }

    @Getter
    @Builder
    public static class MerchantRow {
        private UUID          id;
        private String        name;
        private String        country;
        private String        status;
        private String        onboardingStatus;
        private long          shopCount;
        private LocalDateTime createdAt;
    }

    @Getter
    @Builder
    public static class TerminalRow {
        private UUID   id;
        private String name;
        private String providerName;
        private String providerBrand;
        private String status;
    }

    @Getter
    @Builder
    public static class ActivityRow {
        private Long          id;
        private String        action;
        private String        entityType;
        private String        actorEmail;
        private String        description;
        private LocalDateTime createdAt;
    }

    @Getter
    @Builder
    public static class ChartPoint {
        private LocalDate date;
        private long      count;
    }
}
