package com.payment.orchestration.payment.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import com.payment.orchestration.merchant.auth.MerchantApiPrincipal;
import com.payment.orchestration.payment.dto.CreateWithdrawalRequest;
import com.payment.orchestration.payment.dto.WithdrawalResponse;
import com.payment.orchestration.payment.entity.Withdrawal;
import com.payment.orchestration.payment.entity.WithdrawalAttempt;
import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.WithdrawalStatus;
import com.payment.orchestration.payment.repository.WithdrawalAttemptRepository;
import com.payment.orchestration.payment.repository.WithdrawalRepository;
import com.payment.orchestration.provider.adapter.PaymentProviderAdapter;
import com.payment.orchestration.provider.adapter.ProviderAdapterRegistry;
import com.payment.orchestration.provider.adapter.ProviderCredentials;
import com.payment.orchestration.provider.adapter.ProviderPaymentResult;
import com.payment.orchestration.provider.credentials.CredentialEnvironment;
import com.payment.orchestration.provider.credentials.TerminalCredentialsService;
import com.payment.orchestration.routing.RoutingContext;
import com.payment.orchestration.routing.RoutingService;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.shop.repository.ShopRepository;
import com.payment.orchestration.fee.enums.FeeReferenceType;
import com.payment.orchestration.fee.enums.FeeType;
import com.payment.orchestration.fee.service.FeeCalculationService;
import com.payment.orchestration.ledger.service.LedgerService;
import com.payment.orchestration.webhook.merchant.entity.MerchantWebhookEvent;
import com.payment.orchestration.webhook.merchant.enums.MerchantWebhookStatus;
import com.payment.orchestration.webhook.merchant.repository.MerchantWebhookEventRepository;
import com.payment.orchestration.webhook.merchant.service.MerchantWebhookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WithdrawalService {

    @Value("${app.provider.environment:SANDBOX}")
    private String providerEnvironmentConfig;

    private final WithdrawalRepository         withdrawalRepository;
    private final WithdrawalAttemptRepository  attemptRepository;
    private final ShopRepository               shopRepository;
    private final RoutingService               routingService;
    private final ProviderAdapterRegistry      adapterRegistry;
    private final TerminalCredentialsService   credentialsService;
    private final EncryptionService            encryptionService;
    private final MerchantWebhookEventRepository webhookRepository;
    private final FeeCalculationService          feeCalculationService;
    private final LedgerService                  ledgerService;
    private final ObjectMapper                   objectMapper;

    @Transactional
    public WithdrawalResponse create(CreateWithdrawalRequest request, MerchantApiPrincipal principal) {
        Shop shop = shopRepository.findById(principal.getShopId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));

        if (withdrawalRepository.findByShopIdAndMerchantWithdrawalId(
                shop.getId(), request.getMerchantWithdrawalId()).isPresent()) {
            throw new BusinessException(ErrorCode.DUPLICATE_ENTRY,
                    "Withdrawal with this merchant ID already exists");
        }

        Withdrawal withdrawal = withdrawalRepository.save(Withdrawal.builder()
                .shop(shop)
                .merchantWithdrawalId(request.getMerchantWithdrawalId())
                .amount(request.getAmount())
                .currency(request.getCurrency().toUpperCase())
                .status(WithdrawalStatus.PENDING)
                .description(request.getDescription())
                .beneficiaryName(request.getBeneficiaryName())
                .beneficiaryAccount(request.getBeneficiaryAccount() != null
                        ? encryptionService.encrypt(request.getBeneficiaryAccount()) : null)
                .webhookUrl(request.getWebhookUrl() != null ? request.getWebhookUrl() : shop.getWebhookUrl())
                .routingGroup(request.getRoutingGroup())
                .metadata(request.getMetadata())
                .build());

        executeCascade(withdrawal, shop);
        return WithdrawalResponse.from(withdrawal);
    }

    @Transactional(readOnly = true)
    public WithdrawalResponse getById(UUID id, MerchantApiPrincipal principal) {
        Withdrawal w = withdrawalRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
        if (!w.getShop().getId().equals(principal.getShopId())) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        return WithdrawalResponse.from(w);
    }

    // -------------------------------------------------------------------------

    private void executeCascade(Withdrawal withdrawal, Shop shop) {
        withdrawal.setStatus(WithdrawalStatus.IN_PROGRESS);
        withdrawalRepository.save(withdrawal);

        RoutingContext ctx = RoutingContext.builder()
                .shopId(shop.getId())
                .amount(withdrawal.getAmount())
                .currency(withdrawal.getCurrency())
                .paymentType(PaymentType.WITHDRAWAL)
                .routingGroup(withdrawal.getRoutingGroup())
                .build();

        var chain = routingService.selectCascadeChain(ctx);
        CredentialEnvironment env = CredentialEnvironment.valueOf(providerEnvironmentConfig);

        for (var connector : chain) {
            int attemptNum = attemptRepository.countByWithdrawalId(withdrawal.getId()) + 1;
            String providerCode = connector.getPspTerminal().getProvider().getCode();

            WithdrawalAttempt attempt = attemptRepository.save(WithdrawalAttempt.builder()
                    .withdrawal(withdrawal)
                    .connector(connector)
                    .terminal(connector.getPspTerminal())
                    .providerCode(providerCode)
                    .attemptNumber(attemptNum)
                    .status(PaymentAttemptStatus.PROCESSING)
                    .startedAt(LocalDateTime.now())
                    .build());

            ProviderCredentials credentials;
            try {
                credentials = credentialsService.getActiveForAdapter(
                        connector.getPspTerminal().getId(), env);
            } catch (BusinessException e) {
                credentials = new ProviderCredentials(env.name(), Map.of());
            }

            ProviderPaymentResult result;
            try {
                PaymentProviderAdapter adapter = adapterRegistry.get(providerCode);
                result = adapter.createWithdrawal(withdrawal, attempt, credentials);
            } catch (Exception e) {
                log.error("Withdrawal adapter error: {}", e.getMessage());
                finaliseAttempt(attempt, PaymentAttemptStatus.ERROR, null, null, "ADAPTER_ERROR", e.getMessage(), null);
                continue;
            }

            finaliseAttempt(attempt,
                    result.mappedStatus(),
                    result.providerPaymentRef(),
                    result.providerStatus(),
                    result.errorCode(),
                    result.errorMessage(),
                    result.rawResponse());

            if (result.success()) {
                withdrawal.setSelectedConnector(connector);
                withdrawal.setSelectedTerminal(connector.getPspTerminal());
                withdrawal.setStatus(WithdrawalStatus.SUCCEEDED);
                withdrawalRepository.save(withdrawal);
                var wFee = feeCalculationService.calculate(
                        withdrawal.getId(), FeeReferenceType.WITHDRAWAL,
                        connector, withdrawal.getAmount(), withdrawal.getCurrency(), FeeType.WD);
                ledgerService.recordWithdrawal(
                        withdrawal.getId(), shop.getId(),
                        withdrawal.getCurrency(), withdrawal.getAmount(), wFee.getFeeAmount());
                sendWebhook(withdrawal, shop, "SUCCEEDED");
                return;
            }

            if (!result.retryable()) {
                withdrawal.setStatus(WithdrawalStatus.FAILED);
                withdrawalRepository.save(withdrawal);
                sendWebhook(withdrawal, shop, "FAILED");
                return;
            }
        }

        withdrawal.setStatus(WithdrawalStatus.FAILED);
        withdrawalRepository.save(withdrawal);
        sendWebhook(withdrawal, shop, "FAILED");
    }

    private void finaliseAttempt(WithdrawalAttempt attempt, PaymentAttemptStatus status,
                                  String providerRef, String providerStatus,
                                  String errorCode, String errorMessage, String rawResponse) {
        attempt.setStatus(status);
        attempt.setProviderWithdrawalRef(providerRef);
        attempt.setProviderStatus(providerStatus);
        attempt.setErrorCode(errorCode);
        attempt.setErrorMessage(errorMessage);
        attempt.setRawResponse(rawResponse);
        attempt.setEndedAt(LocalDateTime.now());
        attemptRepository.save(attempt);
    }

    private void sendWebhook(Withdrawal withdrawal, Shop shop, String statusStr) {
        if (shop.getWebhookUrl() == null && withdrawal.getWebhookUrl() == null) return;
        String url = withdrawal.getWebhookUrl() != null ? withdrawal.getWebhookUrl() : shop.getWebhookUrl();
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "eventType",            "WITHDRAWAL_" + statusStr,
                    "withdrawalId",         withdrawal.getId().toString(),
                    "merchantWithdrawalId", withdrawal.getMerchantWithdrawalId(),
                    "status",               statusStr,
                    "amount",               withdrawal.getAmount(),
                    "currency",             withdrawal.getCurrency(),
                    "timestamp",            LocalDateTime.now().toString()
            ));
            webhookRepository.save(MerchantWebhookEvent.builder()
                    .paymentId(withdrawal.getId())    // reuse field for webhook tracking
                    .shopId(shop.getId())
                    .eventType("WITHDRAWAL_" + statusStr)
                    .webhookUrl(url)
                    .payload(payload)
                    .status(MerchantWebhookStatus.PENDING)
                    .build());
        } catch (Exception e) {
            log.error("Failed to enqueue withdrawal webhook: {}", e.getMessage());
        }
    }
}
