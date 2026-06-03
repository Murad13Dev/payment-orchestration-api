package com.payment.orchestration.businessentity.service;

import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.businessentity.dto.BusinessEntityResponse;
import com.payment.orchestration.businessentity.dto.CreateBusinessEntityRequest;
import com.payment.orchestration.businessentity.dto.UpdateBusinessEntityRequest;
import com.payment.orchestration.businessentity.entity.BusinessEntity;
import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.businessentity.enums.EntityType;
import com.payment.orchestration.businessentity.repository.BusinessEntityRepository;
import com.payment.orchestration.common.dto.StatusUpdateRequest;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.merchant.entity.Merchant;
import com.payment.orchestration.merchant.repository.MerchantRepository;
import com.payment.orchestration.provider.entity.Provider;
import com.payment.orchestration.provider.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BusinessEntityService {

    private final BusinessEntityRepository businessEntityRepository;
    private final MerchantRepository       merchantRepository;
    private final ProviderRepository       providerRepository;
    private final AuditLogService          auditLogService;

    @Transactional
    public BusinessEntityResponse create(CreateBusinessEntityRequest request) {
        BusinessEntity be = BusinessEntity.builder()
                .entityType(request.getEntityType())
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

        businessEntityRepository.save(be);

        if (request.getEntityType() == EntityType.MERCHANT) {
            Merchant merchant = Merchant.builder()
                    .businessEntity(be)
                    .websiteUrl(request.getWebsiteUrl())
                    .mcc(request.getMcc())
                    .build();
            merchantRepository.save(merchant);
            auditLogService.log(AuditEntityType.MERCHANT, merchant.getId(),
                    AuditAction.CREATE, "Merchant created: " + request.getName());
            return BusinessEntityResponse.fromMerchant(merchant);
        } else {
            if (request.getProviderType() == null) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Provider type is required for PROVIDER entity");
            }
            Provider provider = Provider.builder()
                    .businessEntity(be)
                    .providerType(request.getProviderType())
                    .providerBrand(request.getProviderBrand())
                    .build();
            providerRepository.save(provider);
            auditLogService.log(AuditEntityType.PROVIDER, provider.getId(),
                    AuditAction.CREATE, "Provider created: " + request.getName());
            return BusinessEntityResponse.fromProvider(provider);
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<BusinessEntityResponse> list(EntityType entityType, BusinessEntityStatus status,
                                                      String search, Pageable pageable) {
        String pattern = "%" + (search != null ? search.toLowerCase() : "") + "%";
        return PageResponse.from(
                businessEntityRepository.findAllForListing(entityType, status, pattern, pageable)
                        .map(be -> be.getMerchant() != null
                                ? BusinessEntityResponse.fromMerchant(be.getMerchant())
                                : BusinessEntityResponse.fromProvider(be.getProvider()))
        );
    }

    @Transactional(readOnly = true)
    public BusinessEntityResponse getById(UUID businessEntityId) {
        BusinessEntity be = businessEntityRepository.findById(businessEntityId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BUSINESS_ENTITY_NOT_FOUND));

        if (be.getEntityType() == EntityType.MERCHANT) {
            Merchant m = merchantRepository.findByBusinessEntityId(businessEntityId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.MERCHANT_NOT_FOUND));
            return BusinessEntityResponse.fromMerchant(m);
        } else {
            Provider p = providerRepository.findByBusinessEntityId(businessEntityId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.PROVIDER_NOT_FOUND));
            return BusinessEntityResponse.fromProvider(p);
        }
    }

    @Transactional
    public BusinessEntityResponse update(UUID businessEntityId, UpdateBusinessEntityRequest request) {
        BusinessEntity be = businessEntityRepository.findById(businessEntityId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BUSINESS_ENTITY_NOT_FOUND));

        be.setName(request.getName());
        if (request.getRegistrationFlow() != null) be.setRegistrationFlow(request.getRegistrationFlow());
        if (request.getRegistryName()     != null) be.setRegistryName(request.getRegistryName());
        if (request.getRegistrationDate() != null) be.setRegistrationDate(request.getRegistrationDate());
        if (request.getCountry()          != null) be.setCountry(request.getCountry().toUpperCase());
        if (request.getRegisteredAddress()!= null) be.setRegisteredAddress(request.getRegisteredAddress());
        if (request.getBusinessEmail()    != null) be.setBusinessEmail(request.getBusinessEmail());
        if (request.getContactEmail()     != null) be.setContactEmail(request.getContactEmail());
        if (request.getContactPhone()     != null) be.setContactPhone(request.getContactPhone());
        if (request.getBaseCurrency()     != null) be.setBaseCurrency(request.getBaseCurrency().toUpperCase());
        businessEntityRepository.save(be);

        if (be.getEntityType() == EntityType.MERCHANT) {
            Merchant m = merchantRepository.findByBusinessEntityId(businessEntityId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.MERCHANT_NOT_FOUND));
            if (request.getWebsiteUrl() != null) m.setWebsiteUrl(request.getWebsiteUrl());
            if (request.getMcc()        != null) m.setMcc(request.getMcc());
            merchantRepository.save(m);
            auditLogService.log(AuditEntityType.MERCHANT, m.getId(), AuditAction.UPDATE, "Merchant updated: " + request.getName());
            return BusinessEntityResponse.fromMerchant(m);
        } else {
            Provider p = providerRepository.findByBusinessEntityId(businessEntityId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.PROVIDER_NOT_FOUND));
            if (request.getProviderType()  != null) p.setProviderType(request.getProviderType());
            if (request.getProviderBrand() != null) p.setProviderBrand(request.getProviderBrand());
            providerRepository.save(p);
            auditLogService.log(AuditEntityType.PROVIDER, p.getId(), AuditAction.UPDATE, "Provider updated: " + request.getName());
            return BusinessEntityResponse.fromProvider(p);
        }
    }

    @Transactional
    public BusinessEntityResponse updateStatus(UUID businessEntityId, StatusUpdateRequest request) {
        BusinessEntity be = businessEntityRepository.findById(businessEntityId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BUSINESS_ENTITY_NOT_FOUND));
        be.setStatus(request.getStatus());
        businessEntityRepository.save(be);

        return getById(businessEntityId);
    }
}
