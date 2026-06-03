package com.payment.orchestration.routing;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.connector.entity.ConnectorFilter;
import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.connector.enums.ConnectorFilterType;
import com.payment.orchestration.connector.repository.ShopConnectorRepository;
import com.payment.orchestration.terminal.enums.PspTerminalStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoutingService {

    private final ShopConnectorRepository connectorRepository;
    private final SecureRandom            random = new SecureRandom();

    /**
     * Selects the single best connector (one SQL call, weight-based within top priority).
     * Use this for non-cascade direct payment routing.
     */
    @Transactional(readOnly = true)
    public ShopConnector select(RoutingContext ctx) {
        List<ShopConnector> chain = selectCascadeChain(ctx);
        int topPriority = chain.get(0).getPriority();
        List<ShopConnector> topGroup = chain.stream()
                .filter(c -> c.getPriority() == topPriority)
                .collect(Collectors.toList());
        return selectByWeight(topGroup);
    }

    /**
     * Returns ALL eligible connectors ordered for cascade execution:
     * priority ASC, then weight DESC within same priority.
     * CascadeService iterates this list and stops on first success.
     */
    @Transactional(readOnly = true)
    public List<ShopConnector> selectCascadeChain(RoutingContext ctx) {
        List<ShopConnector> eligible = connectorRepository
                .findActiveByShopWithFilters(ctx.shopId())
                .stream()
                .filter(c -> c.getPspTerminal().getStatus() == PspTerminalStatus.ACTIVE)
                .filter(c -> passesFilters(c, ctx))
                .sorted(Comparator
                        .comparingInt(ShopConnector::getPriority)
                        .thenComparing(Comparator.comparingInt(ShopConnector::getWeight).reversed()))
                .collect(Collectors.toList());

        if (eligible.isEmpty()) {
            throw new BusinessException(ErrorCode.NO_CONNECTOR_AVAILABLE);
        }
        return eligible;
    }

    // -------------------------------------------------------------------------
    // Filter evaluation
    // -------------------------------------------------------------------------

    private boolean passesFilters(ShopConnector connector, RoutingContext ctx) {
        Map<ConnectorFilterType, List<String>> fm = buildFilterMap(connector);

        // Terminal currency must match if set
        if (connector.getTerminalCurrency() != null && ctx.currency() != null
                && !connector.getTerminalCurrency().equalsIgnoreCase(ctx.currency())) {
            return false;
        }

        if (!matchesOneOf(fm.get(ConnectorFilterType.CURRENCY), ctx.currency())) return false;

        if (!matchesOneOf(fm.get(ConnectorFilterType.PAYMENT_METHOD),
                ctx.paymentMethod() != null ? ctx.paymentMethod().name() : null)) return false;

        if (!matchesOneOf(fm.get(ConnectorFilterType.PAYMENT_TYPE),
                ctx.paymentType() != null ? ctx.paymentType().name() : null)) return false;

        if (!passesAmountMin(fm.get(ConnectorFilterType.AMOUNT_MIN), ctx.amount())) return false;
        if (!passesAmountMax(fm.get(ConnectorFilterType.AMOUNT_MAX), ctx.amount())) return false;

        if (!matchesOneOf(fm.get(ConnectorFilterType.COUNTRY), ctx.customerCountry())) return false;

        // IP_COUNTRY: only evaluated when caller resolved the IP to a country
        if (ctx.customerIpCountry() != null) {
            if (!matchesOneOf(fm.get(ConnectorFilterType.IP_COUNTRY), ctx.customerIpCountry())) return false;
        }

        if (!passesEmailWhitelist(fm.get(ConnectorFilterType.EMAIL_WHITELIST), ctx.customerEmailPlain())) return false;
        if (!passesEmailBlacklist(fm.get(ConnectorFilterType.EMAIL_BLACKLIST), ctx.customerEmailPlain())) return false;

        if (!matchesOneOf(fm.get(ConnectorFilterType.ROUTING_GROUP), ctx.routingGroup())) return false;

        return true;
    }

    private Map<ConnectorFilterType, List<String>> buildFilterMap(ShopConnector connector) {
        Map<ConnectorFilterType, List<String>> map = new EnumMap<>(ConnectorFilterType.class);
        for (ConnectorFilter f : connector.getFilters()) {
            map.computeIfAbsent(f.getFilterType(), k -> new java.util.ArrayList<>())
               .add(f.getFilterValue());
        }
        return map;
    }

    /**
     * No filter entries of this type → passes.
     * Entries exist → actual value must match at least one (case-insensitive).
     */
    private boolean matchesOneOf(List<String> filterValues, String actual) {
        if (filterValues == null || filterValues.isEmpty()) return true;
        if (actual == null) return false;
        return filterValues.stream().anyMatch(v -> v.equalsIgnoreCase(actual));
    }

    private boolean passesAmountMin(List<String> values, Long amount) {
        if (values == null || values.isEmpty()) return true;
        if (amount == null) return false;
        try {
            long min = Long.parseLong(values.get(0));
            return amount >= min;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private boolean passesAmountMax(List<String> values, Long amount) {
        if (values == null || values.isEmpty()) return true;
        if (amount == null) return false;
        try {
            long max = Long.parseLong(values.get(0));
            return amount <= max;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private boolean passesEmailWhitelist(List<String> whitelist, String email) {
        if (whitelist == null || whitelist.isEmpty()) return true;
        if (email == null) return false;
        String lower = email.toLowerCase();
        return whitelist.stream().anyMatch(w -> w.equalsIgnoreCase(lower));
    }

    private boolean passesEmailBlacklist(List<String> blacklist, String email) {
        if (blacklist == null || blacklist.isEmpty()) return true;
        if (email == null) return true;
        String lower = email.toLowerCase();
        return blacklist.stream().noneMatch(b -> b.equalsIgnoreCase(lower));
    }

    // -------------------------------------------------------------------------
    // Weight-based selection
    // -------------------------------------------------------------------------

    private ShopConnector selectByWeight(List<ShopConnector> group) {
        if (group.size() == 1) return group.get(0);

        int total = group.stream().mapToInt(ShopConnector::getWeight).sum();
        if (total <= 0) return group.get(0);

        int roll = random.nextInt(total);
        int cumulative = 0;
        for (ShopConnector c : group) {
            cumulative += c.getWeight();
            if (roll < cumulative) return c;
        }
        return group.get(group.size() - 1);
    }
}
