package com.payment.orchestration.dashboard.service;

import com.payment.orchestration.auditlog.repository.AuditLogRepository;
import com.payment.orchestration.businessentity.enums.EntityType;
import com.payment.orchestration.businessentity.repository.BusinessEntityRepository;
import com.payment.orchestration.connector.repository.ShopConnectorRepository;
import com.payment.orchestration.dashboard.dto.DashboardStatsResponse;
import com.payment.orchestration.dashboard.dto.DashboardStatsResponse.*;
import com.payment.orchestration.shop.repository.ShopRepository;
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
    private final AuditLogRepository        auditLogRepository;

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {
        return DashboardStatsResponse.builder()
                .counters(buildCounters())
                .topMerchants(buildTopMerchants())
                .terminalHealth(buildTerminalHealth())
                .recentActivity(buildRecentActivity())
                .activityChart(buildActivityChart())
                .build();
    }

    private Counters buildCounters() {
        long merchants  = businessEntityRepository.countByEntityType(EntityType.MERCHANT);
        long providers  = businessEntityRepository.countByEntityType(EntityType.PROVIDER);
        long terminals  = pspTerminalRepository.count();
        long shops      = shopRepository.count();
        long connectors = shopConnectorRepository.count();

        return Counters.builder()
                .merchants(merchants)
                .providers(providers)
                .terminals(terminals)
                .shops(shops)
                .connectors(connectors)
                .build();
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
