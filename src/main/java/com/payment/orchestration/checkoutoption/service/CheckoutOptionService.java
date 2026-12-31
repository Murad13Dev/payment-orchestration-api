package com.payment.orchestration.checkoutoption.service;

import com.payment.orchestration.checkoutoption.dto.*;
import com.payment.orchestration.checkoutoption.entity.CheckoutOption;
import com.payment.orchestration.checkoutoption.entity.CheckoutOptionAdditionalField;
import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import com.payment.orchestration.checkoutoption.repository.CheckoutOptionRepository;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.connector.repository.ShopConnectorRepository;
import com.payment.orchestration.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CheckoutOptionService {

    private final CheckoutOptionRepository checkoutOptionRepository;
    private final ShopRepository           shopRepository;
    private final ShopConnectorRepository  shopConnectorRepository;
    private final AuditLogService          auditLogService;

    @Transactional
    public CheckoutOptionResponse create(CreateCheckoutOptionRequest request) {
        var shop = shopRepository.findById(request.getShopId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));

        ShopConnector connector = null;
        if (request.getConnectorId() != null) {
            connector = shopConnectorRepository.findById(request.getConnectorId())
                    .filter(c -> c.getShop().getId().equals(shop.getId()))
                    .orElseThrow(() -> new BusinessException(ErrorCode.CONNECTOR_NOT_FOUND));
        }

        CheckoutOption option = CheckoutOption.builder()
                .shop(shop)
                .connector(connector)
                .name(request.getName())
                .customName(request.getCustomName())
                .paymentMethod(request.getPaymentMethod())
                .paymentType(request.getPaymentType() != null ? request.getPaymentType() : com.payment.orchestration.checkoutoption.enums.PaymentType.DEPOSIT)
                .currency(request.getCurrency())
                .minAmount(request.getMinAmount())
                .maxAmount(request.getMaxAmount())
                .predefinedAmount1(request.getPredefinedAmount1())
                .predefinedAmount2(request.getPredefinedAmount2())
                .predefinedAmount3(request.getPredefinedAmount3())
                .defaultAmount(request.getDefaultAmount())
                .customerCountry(request.getCustomerCountry())
                .routingGroup(request.getRoutingGroup())
                .footerText(request.getFooterText())
                .iconUrl(request.getIconUrl())
                .exitIframe(request.isExitIframe())
                .sortOrder(request.getSortOrder())
                .status(request.getStatus() != null ? request.getStatus() : CheckoutOptionStatus.ENABLED)
                .build();

        CheckoutOptionResponse response = CheckoutOptionResponse.from(checkoutOptionRepository.save(option), false);
        auditLogService.log(AuditEntityType.CHECKOUT_OPTION, option.getId(),
                AuditAction.CREATE, "Checkout option created: " + request.getName());
        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<CheckoutOptionResponse> list(UUID shopId, CheckoutOptionStatus status, Pageable pageable) {
        var page = shopId != null
                ? checkoutOptionRepository.findAllByShopWithFilters(shopId, status, pageable)
                : checkoutOptionRepository.findAllWithFilters(status, pageable);
        return PageResponse.from(page.map(o -> CheckoutOptionResponse.from(o, false)));
    }

    @Transactional(readOnly = true)
    public CheckoutOptionResponse getById(UUID id) {
        return CheckoutOptionResponse.from(findWithFieldsOrThrow(id), true);
    }

    @Transactional
    public CheckoutOptionResponse update(UUID id, UpdateCheckoutOptionRequest request) {
        CheckoutOption option = findOrThrow(id);
        option.setName(request.getName());
        option.setIconUrl(request.getIconUrl());
        option.setDescription(request.getDescription());
        option.setSortOrder(request.getSortOrder());
        return CheckoutOptionResponse.from(checkoutOptionRepository.save(option), false);
    }

    @Transactional
    public CheckoutOptionResponse updateStatus(UUID id, CheckoutOptionStatusUpdateRequest request) {
        CheckoutOption option = findOrThrow(id);
        option.setStatus(request.getStatus());
        CheckoutOptionResponse response = CheckoutOptionResponse.from(checkoutOptionRepository.save(option), false);
        auditLogService.log(AuditEntityType.CHECKOUT_OPTION, id,
                AuditAction.STATUS_CHANGED, "Checkout option status changed to: " + request.getStatus());
        return response;
    }

    @Transactional
    public CheckoutOptionResponse updateAdditionalFields(UUID id, UpdateAdditionalFieldsRequest request) {
        CheckoutOption option = findWithFieldsOrThrow(id);

        List<CheckoutOptionAdditionalField> newFields = request.getFields().stream()
                .map(f -> CheckoutOptionAdditionalField.builder()
                        .checkoutOption(option)
                        .fieldType(f.getFieldType())
                        .required(f.isRequired())
                        .sortOrder(f.getSortOrder())
                        .build())
                .toList();

        option.getAdditionalFields().clear();
        option.getAdditionalFields().addAll(newFields);

        CheckoutOptionResponse response = CheckoutOptionResponse.from(checkoutOptionRepository.save(option), true);
        auditLogService.log(AuditEntityType.CHECKOUT_OPTION, id,
                AuditAction.ADDITIONAL_FIELDS_UPDATED,
                "Additional fields updated: " + request.getFields().size() + " field(s)");
        return response;
    }

    private CheckoutOption findOrThrow(UUID id) {
        return checkoutOptionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKOUT_OPTION_NOT_FOUND));
    }

    private CheckoutOption findWithFieldsOrThrow(UUID id) {
        return checkoutOptionRepository.findByIdWithFields(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKOUT_OPTION_NOT_FOUND));
    }
}
