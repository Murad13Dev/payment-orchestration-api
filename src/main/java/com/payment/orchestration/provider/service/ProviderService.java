package com.payment.orchestration.provider.service;

import com.payment.orchestration.businessentity.entity.BusinessEntity;
import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.businessentity.repository.BusinessEntityRepository;
import com.payment.orchestration.common.dto.StatusUpdateRequest;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.provider.dto.CreateProviderRequest;
import com.payment.orchestration.provider.dto.ProviderResponse;
import com.payment.orchestration.provider.entity.Provider;
import com.payment.orchestration.provider.enums.ProviderType;
import com.payment.orchestration.provider.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProviderService {

    private final ProviderRepository       providerRepository;
    private final BusinessEntityRepository businessEntityRepository;
    private final AuditLogService          auditLogService;

    @Transactional
    public ProviderResponse create(CreateProviderRequest request) {
        BusinessEntity businessEntity = BusinessEntity.builder()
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

        Provider provider = Provider.builder()
                .businessEntity(businessEntity)
                .providerType(request.getProviderType())
                .providerBrand(request.getProviderBrand())
                .build();

        ProviderResponse response = ProviderResponse.from(providerRepository.save(provider));
        auditLogService.log(AuditEntityType.PROVIDER, provider.getId(),
                AuditAction.CREATE, "Provider created: " + request.getName());
        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProviderResponse> list(BusinessEntityStatus status, ProviderType type,
                                               String search, Pageable pageable) {
        String pattern = "%" + (search != null ? search.toLowerCase() : "") + "%";
        return PageResponse.from(
                providerRepository.findAllWithFilters(status, type, pattern, pageable)
                        .map(ProviderResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public ProviderResponse getById(UUID id) {
        return ProviderResponse.from(findOrThrow(id));
    }

    @Transactional
    public ProviderResponse updateStatus(UUID id, StatusUpdateRequest request) {
        Provider provider = findOrThrow(id);
        provider.getBusinessEntity().setStatus(request.getStatus());
        businessEntityRepository.save(provider.getBusinessEntity());
        auditLogService.log(AuditEntityType.PROVIDER, id,
                AuditAction.STATUS_CHANGED, "Provider status changed to: " + request.getStatus());
        return ProviderResponse.from(provider);
    }

    private Provider findOrThrow(UUID id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PROVIDER_NOT_FOUND));
    }
}
