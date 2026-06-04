package com.payment.orchestration.connector.service;

import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.connector.dto.*;
import com.payment.orchestration.connector.entity.ConnectorFilter;
import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.connector.enums.ConnectorStatus;
import com.payment.orchestration.connector.repository.ShopConnectorRepository;
import com.payment.orchestration.shop.repository.ShopRepository;
import com.payment.orchestration.terminal.repository.PspTerminalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConnectorService {

    private final ShopConnectorRepository connectorRepository;
    private final ShopRepository          shopRepository;
    private final PspTerminalRepository   terminalRepository;
    private final AuditLogService         auditLogService;

    @Transactional
    public ConnectorResponse create(CreateConnectorRequest request) {
        var shop = shopRepository.findById(request.getShopId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));

        var terminal = terminalRepository.findById(request.getPspTerminalId())
                .orElseThrow(() -> new BusinessException(ErrorCode.TERMINAL_NOT_FOUND));

        ShopConnector connector = ShopConnector.builder()
                .shop(shop)
                .pspTerminal(terminal)
                .name(request.getName())
                .paymentMethod(request.getPaymentMethod())
                .terminalCurrency(request.getTerminalCurrency())
                .priority(request.getPriority())
                .weight(request.getWeight())
                .dpMinCommission(request.getDpMinCommission() != null ? request.getDpMinCommission() : java.math.BigDecimal.ZERO)
                .dpCommissionPercent(request.getDpCommissionPercent() != null ? request.getDpCommissionPercent() : java.math.BigDecimal.ZERO)
                .wdMinCommission(request.getWdMinCommission() != null ? request.getWdMinCommission() : java.math.BigDecimal.ZERO)
                .wdCommissionPercent(request.getWdCommissionPercent() != null ? request.getWdCommissionPercent() : java.math.BigDecimal.ZERO)
                .status(ConnectorStatus.ACTIVE)
                .build();

        ConnectorResponse response = ConnectorResponse.from(connectorRepository.save(connector), false);
        auditLogService.log(AuditEntityType.CONNECTOR, connector.getId(),
                AuditAction.CREATE, "Connector created: " + request.getName());
        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<ConnectorResponse> list(UUID shopId, UUID pspTerminalId, ConnectorStatus status, Pageable pageable) {
        var page = pspTerminalId != null
                ? connectorRepository.findAllByTerminalWithFilters(pspTerminalId, status, pageable)
                : shopId != null
                    ? connectorRepository.findAllByShopWithFilters(shopId, status, pageable)
                    : connectorRepository.findAllWithFilters(status, pageable);
        return PageResponse.from(page.map(c -> ConnectorResponse.from(c, false)));
    }

    @Transactional(readOnly = true)
    public ConnectorResponse getById(UUID id) {
        return ConnectorResponse.from(findWithFiltersOrThrow(id), true);
    }

    @Transactional
    public ConnectorResponse updateStatus(UUID id, ConnectorStatusUpdateRequest request) {
        ShopConnector connector = findOrThrow(id);
        connector.setStatus(request.getStatus());
        ConnectorResponse response = ConnectorResponse.from(connectorRepository.save(connector), false);
        auditLogService.log(AuditEntityType.CONNECTOR, id,
                AuditAction.STATUS_CHANGED, "Connector status changed to: " + request.getStatus());
        return response;
    }

    @Transactional
    public ConnectorResponse updateFilters(UUID id, UpdateConnectorFiltersRequest request) {
        ShopConnector connector = findWithFiltersOrThrow(id);

        List<ConnectorFilter> newFilters = request.getFilters().stream()
                .map(f -> ConnectorFilter.builder()
                        .connector(connector)
                        .filterType(f.getFilterType())
                        .filterValue(f.getFilterValue())
                        .build())
                .toList();

        connector.getFilters().clear();
        connector.getFilters().addAll(newFilters);

        ConnectorResponse response = ConnectorResponse.from(connectorRepository.save(connector), true);
        auditLogService.log(AuditEntityType.CONNECTOR, id,
                AuditAction.FILTERS_UPDATED,
                "Connector filters updated: " + request.getFilters().size() + " filter(s)");
        return response;
    }

    private ShopConnector findOrThrow(UUID id) {
        return connectorRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CONNECTOR_NOT_FOUND));
    }

    private ShopConnector findWithFiltersOrThrow(UUID id) {
        return connectorRepository.findByIdWithFilters(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CONNECTOR_NOT_FOUND));
    }
}
