package com.payment.orchestration.dashboard.service;

import com.payment.orchestration.apikey.repository.ShopApiKeyRepository;
import com.payment.orchestration.auditlog.repository.AuditLogRepository;
import com.payment.orchestration.businessentity.enums.EntityType;
import com.payment.orchestration.businessentity.repository.BusinessEntityRepository;
import com.payment.orchestration.checkoutoption.repository.CheckoutOptionRepository;
import com.payment.orchestration.connector.repository.ShopConnectorRepository;
import com.payment.orchestration.dashboard.dto.DashboardStatsResponse;
import com.payment.orchestration.dashboard.dto.DashboardStatsResponse.*;
import com.payment.orchestration.shop.enums.ShopStatus;
import com.payment.orchestration.shop.repository.ShopRepository;
import com.payment.orchestration.terminal.enums.PspTerminalStatus;
import com.payment.orchestration.terminal.repository.PspTerminalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final BusinessEntityRepository  businessEntityRepository;
    private final PspTerminalRepository     pspTerminalRepository;
    private final ShopRepository            shopRepository;
    private final ShopConnectorRepository   shopConnectorRepository;
    private final CheckoutOptionRepository  checkoutOptionRepository;
    private final ShopApiKeyRepository      shopApiKeyRepository;
    private final AuditLogRepository        auditLogRepository;

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {
        return DashboardStatsResponse.builder()
                .counters(buildCounters())
                .warnings(buildWarnings())
                .topMerchants(buildTopMerchants())
                .terminalHealth(buildTerminalHealth())
                .recentActivity(buildRecentActivity())
                .activityChart(buildActivityChart())
                .build();
    }

    private Counters buildCounters() {
        long merchants        = businessEntityRepository.countByEntityType(EntityType.MERCHANT);
        long providers        = businessEntityRepository.countByEntityType(EntityType.PROVIDER);
        long terminals        = pspTerminalRepository.count();
        long disabledTerminals= pspTerminalRepository.countByStatus(PspTerminalStatus.DISABLED);
        long shops            = shopRepository.count();
        long activeShops      = shopRepository.countByStatus(ShopStatus.ACTIVE);
        long inactiveShops    = shopRepository.countByStatus(ShopStatus.INACTIVE);
        long connectors       = shopConnectorRepository.count();
        long checkoutOptions  = checkoutOptionRepository.count();
        long apiKeys          = shopApiKeyRepository.count();

        return Counters.builder()
                .merchants(merchants)
                .providers(providers)
                .terminals(terminals)
                .disabledTerminals(disabledTerminals)
                .shops(shops)
                .activeShops(activeShops)
                .inactiveShops(inactiveShops)
                .connectors(connectors)
                .checkoutOptions(checkoutOptions)
                .apiKeys(apiKeys)
                .build();
    }

    private List<Warning> buildWarnings() {
        List<Warning> warnings = new ArrayList<>();

        long shopsNoConnector = shopRepository.countShopsWithoutActiveConnector();
        if (shopsNoConnector > 0) {
            warnings.add(Warning.builder()
                    .type("SHOPS_WITHOUT_CONNECTORS")
                    .severity("HIGH")
                    .message(shopsNoConnector + " shop(s) have no active connectors — payments cannot be routed")
                    .count(shopsNoConnector)
                    .build());
        }

        long activeShopsNoKey = shopRepository.countActiveShopsWithoutApiKey();
        if (activeShopsNoKey > 0) {
            warnings.add(Warning.builder()
                    .type("ACTIVE_SHOPS_WITHOUT_API_KEYS")
                    .severity("HIGH")
                    .message(activeShopsNoKey + " active shop(s) have no active API keys")
                    .count(activeShopsNoKey)
                    .build());
        }

        long activeConnDisabledTerm = shopConnectorRepository.countActiveConnectorsWithDisabledTerminal();
        if (activeConnDisabledTerm > 0) {
            warnings.add(Warning.builder()
                    .type("DISABLED_TERMINALS_IN_CONNECTORS")
                    .severity("HIGH")
                    .message(activeConnDisabledTerm + " active connector(s) reference disabled PSP terminals")
                    .count(activeConnDisabledTerm)
                    .build());
        }

        long optionsNoConnector = checkoutOptionRepository.countEnabledWithoutConnector();
        if (optionsNoConnector > 0) {
            warnings.add(Warning.builder()
                    .type("CHECKOUT_OPTIONS_WITHOUT_CONNECTOR")
                    .severity("MEDIUM")
                    .message(optionsNoConnector + " enabled checkout option(s) have no linked connector")
                    .count(optionsNoConnector)
                    .build());
        }

        long shopsNoWebhook = shopRepository.countShopsMissingWebhook();
        if (shopsNoWebhook > 0) {
            warnings.add(Warning.builder()
                    .type("SHOPS_MISSING_WEBHOOK")
                    .severity("MEDIUM")
                    .message(shopsNoWebhook + " shop(s) are missing a webhook URL")
                    .count(shopsNoWebhook)
                    .build());
        }

        long shopsNoReturn = shopRepository.countShopsMissingReturnUrl();
        if (shopsNoReturn > 0) {
            warnings.add(Warning.builder()
                    .type("SHOPS_MISSING_RETURN_URL")
                    .severity("LOW")
                    .message(shopsNoReturn + " shop(s) are missing a return URL")
                    .count(shopsNoReturn)
                    .build());
        }

        return warnings;
    }

    private List<MerchantRow> buildTopMerchants() {
        return businessEntityRepository
                .findAllForListing(EntityType.MERCHANT, null, "%",
                        PageRequest.of(0, 5, Sort.by("createdAt").descending()))
                .stream()
                .map(be -> {
                    long shopCount = be.getMerchant() != null
                            ? shopRepository.findByMerchantId(be.getMerchant().getId()).size()
                            : 0L;
                    String onboarding = be.getMerchant() != null
                            ? be.getMerchant().getOnboardingStatus().name()
                            : null;
                    return MerchantRow.builder()
                            .id(be.getId())
                            .name(be.getName())
                            .country(be.getCountry())
                            .status(be.getStatus().name())
                            .onboardingStatus(onboarding)
                            .shopCount(shopCount)
                            .createdAt(be.getCreatedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    private List<TerminalRow> buildTerminalHealth() {
        return pspTerminalRepository
                .findAllWithFilters(null, "%", PageRequest.of(0, 10, Sort.by("createdAt").descending()))
                .stream()
                .map(t -> TerminalRow.builder()
                        .id(t.getId())
                        .name(t.getName())
                        .providerName(t.getProvider().getBusinessEntity().getName())
                        .providerBrand(t.getProviderBrand())
                        .status(t.getStatus().name())
                        .build())
                .collect(Collectors.toList());
    }

    private List<ActivityRow> buildRecentActivity() {
        return auditLogRepository
                .findAll(PageRequest.of(0, 10, Sort.by("createdAt").descending()))
                .stream()
                .map(log -> ActivityRow.builder()
                        .id(log.getId())
                        .action(log.getAction().name())
                        .entityType(log.getEntityType().name())
                        .actorEmail(log.getActorEmail())
                        .description(log.getDescription())
                        .createdAt(log.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    private List<ChartPoint> buildActivityChart() {
        LocalDateTime from = LocalDate.now().minusDays(6).atStartOfDay();
        List<Object[]> rows = auditLogRepository.countByDayAfter(from);

        Map<LocalDate, Long> countsByDay = rows.stream()
                .collect(Collectors.toMap(
                        r -> ((java.sql.Date) r[0]).toLocalDate(),
                        r -> (Long) r[1]
                ));

        List<ChartPoint> chart = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            chart.add(ChartPoint.builder()
                    .date(day)
                    .count(countsByDay.getOrDefault(day, 0L))
                    .build());
        }
        return chart;
    }
}
