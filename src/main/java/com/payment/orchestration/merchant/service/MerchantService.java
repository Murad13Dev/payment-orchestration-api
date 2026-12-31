package com.payment.orchestration.merchant.service;

import com.payment.orchestration.businessentity.entity.BusinessEntity;
import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.businessentity.enums.EntityType;
import com.payment.orchestration.businessentity.repository.BusinessEntityRepository;
import com.payment.orchestration.common.dto.StatusUpdateRequest;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.merchant.dto.CreateMerchantRequest;
import com.payment.orchestration.merchant.dto.MerchantResponse;
import com.payment.orchestration.merchant.entity.Merchant;
import com.payment.orchestration.merchant.repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository       merchantRepository;
    private final BusinessEntityRepository businessEntityRepository;
    private final AuditLogService          auditLogService;

    @Transactional
    public MerchantResponse create(CreateMerchantRequest request) {
        BusinessEntity businessEntity = BusinessEntity.builder()
                .entityType(EntityType.MERCHANT)
                .name(request.getName())
                .registrationFlow(request.getRegistrationFlow())
                .registryName(request.getRegistryName())
                .registrationDate(request.getRegistrationDate())
                .country(request.getCountry() != null ? request.getCountry().toUpperCase() : null)
                .registeredAddress(request.getRegisteredAddress())
                .businessEmail(request.getBusinessEmail())
                .contactEmail(request.getContactEmail())
                .contactPhone(request.getContactPhone())
                .baseCurrency(request.getBaseCurrency() != null ? request.getBaseCurrency().toUpperCase() : "USD")
                .status(BusinessEntityStatus.ACTIVE)
                .build();

        businessEntityRepository.save(businessEntity);

        Merchant merchant = Merchant.builder()
                .businessEntity(businessEntity)
                .build();

        MerchantResponse response = MerchantResponse.from(merchantRepository.save(merchant));
        auditLogService.log(AuditEntityType.MERCHANT, merchant.getId(),
                AuditAction.CREATE, "Merchant created: " + request.getName());
        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<MerchantResponse> list(BusinessEntityStatus status, String search, Pageable pageable) {
        String pattern = "%" + (search != null ? search.toLowerCase() : "") + "%";
        return PageResponse.from(
                merchantRepository.findAllWithFilters(status, pattern, pageable)
                        .map(MerchantResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public MerchantResponse getById(UUID id) {
        return MerchantResponse.from(findOrThrow(id));
    }

    @Transactional
    public MerchantResponse updateStatus(UUID id, StatusUpdateRequest request) {
        Merchant merchant = findOrThrow(id);
        merchant.getBusinessEntity().setStatus(request.getStatus());
        businessEntityRepository.save(merchant.getBusinessEntity());
        auditLogService.log(AuditEntityType.MERCHANT, id,
                AuditAction.STATUS_CHANGED, "Merchant status changed to: " + request.getStatus());
        return MerchantResponse.from(merchant);
    }

    private Merchant findOrThrow(UUID id) {
        return merchantRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MERCHANT_NOT_FOUND));
    }
}
