package com.payment.orchestration.admin.seeder;

import com.payment.orchestration.apikey.entity.ShopApiKey;
import com.payment.orchestration.apikey.enums.ApiKeyStatus;
import com.payment.orchestration.apikey.repository.ShopApiKeyRepository;
import com.payment.orchestration.businessentity.entity.BusinessEntity;
import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.businessentity.enums.EntityType;
import com.payment.orchestration.businessentity.enums.RegistrationFlow;
import com.payment.orchestration.businessentity.repository.BusinessEntityRepository;
import com.payment.orchestration.checkoutoption.entity.CheckoutOption;
import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import com.payment.orchestration.checkoutoption.repository.CheckoutOptionRepository;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.connector.enums.ConnectorStatus;
import com.payment.orchestration.connector.repository.ShopConnectorRepository;
import com.payment.orchestration.merchant.entity.Merchant;
import com.payment.orchestration.merchant.repository.MerchantRepository;
import com.payment.orchestration.provider.entity.Provider;
import com.payment.orchestration.provider.enums.ProviderType;
import com.payment.orchestration.provider.repository.ProviderRepository;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.shop.entity.ShopCheckoutSettings;
import com.payment.orchestration.shop.entity.ShopProcessingSettings;
import com.payment.orchestration.shop.enums.ShopStatus;
import com.payment.orchestration.shop.repository.ShopCheckoutSettingsRepository;
import com.payment.orchestration.shop.repository.ShopProcessingSettingsRepository;
import com.payment.orchestration.shop.repository.ShopRepository;
import com.payment.orchestration.terminal.entity.PspTerminal;
import com.payment.orchestration.terminal.enums.PspTerminalStatus;
import com.payment.orchestration.terminal.repository.PspTerminalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@Profile("!prod")   // runs in local + dev, never in production
@Order(10)          // after SuperAdminSeeder (order 0 by default)
public class SampleDataSeeder implements ApplicationRunner {

    private final BusinessEntityRepository       businessEntityRepository;
    private final MerchantRepository             merchantRepository;
    private final ProviderRepository             providerRepository;
    private final PspTerminalRepository          terminalRepository;
    private final ShopRepository                 shopRepository;
    private final ShopProcessingSettingsRepository processingRepo;
    private final ShopCheckoutSettingsRepository   checkoutSettingsRepo;
    private final ShopConnectorRepository        connectorRepository;
    private final CheckoutOptionRepository       checkoutOptionRepository;
    private final ShopApiKeyRepository           apiKeyRepository;
    private final EncryptionService              encryptionService;

    private final SecureRandom random = new SecureRandom();

    @Override
    public void run(ApplicationArguments args) {
        if (merchantRepository.count() > 0) {
            log.info("Sample data already present — skipping seed");
            return;
        }

        log.info("Seeding sample data...");

        // ── Merchants ─────────────────────────────────────────────────────────
        Merchant acme     = createMerchant("Acme Corp",    "Acme Ltd",     "US", "billing@acme.com",    "https://acme.com",    "5411");
        Merchant globalshop = createMerchant("GlobalShop", "GlobalShop AG","DE", "pay@globalshop.de",   "https://globalshop.de","5999");

        // ── Providers ─────────────────────────────────────────────────────────
        Provider stripe = createProvider("Stripe Payments", "Stripe Inc",  "US", "api@stripe.com",  ProviderType.PSP,  "Stripe", "MOCK");
        Provider adyen  = createProvider("Adyen BV",        "Adyen BV",    "NL", "api@adyen.com",   ProviderType.PSP,  "Adyen",  "MOCK");

        // ── PSP Terminals ─────────────────────────────────────────────────────
        PspTerminal stripeUSD = createTerminal(stripe, "Stripe USD Terminal",
                Map.of("apiKey", "sk_test_SAMPLE", "merchantId", "acct_sample001", "environment", "sandbox"));
        PspTerminal stripeEUR = createTerminal(stripe, "Stripe EUR Terminal",
                Map.of("apiKey", "sk_test_SAMPLE", "merchantId", "acct_sample002", "environment", "sandbox"));
        PspTerminal adyenUSD  = createTerminal(adyen,  "Adyen USD Terminal",
                Map.of("apiKey", "AQEjhmf...", "merchantAccount", "AcmeECOM", "environment", "test"));

        // ── Shops ─────────────────────────────────────────────────────────────
        Shop acmeMain  = createShop(acme,       "Acme Main Store",   "Acme Online",  "https://acme.com",       "US", "https://acme.com/return",  "https://acme.com/webhook");
        Shop acmeMobile= createShop(acme,       "Acme Mobile App",   "Acme App",     "https://app.acme.com",   "US", "https://acme.com/return",  "https://acme.com/webhook");
        Shop globalMain= createShop(globalshop, "GlobalShop EU",     "GlobalShop",   "https://globalshop.de",  "DE", "https://globalshop.de/ok", "https://globalshop.de/wh");

        // ── Connectors ────────────────────────────────────────────────────────
        createConnector(acmeMain,   stripeUSD, "Stripe Primary",  "CARD", "USD", 1, 70);
        createConnector(acmeMain,   adyenUSD,  "Adyen Fallback",  "CARD", "USD", 2, 30);
        createConnector(acmeMobile, stripeUSD, "Stripe Mobile",   "CARD", "USD", 1, 100);
        createConnector(globalMain, stripeEUR, "Stripe Europe",   "CARD", "EUR", 1, 60);
        createConnector(globalMain, adyenUSD,  "Adyen Europe",    "CARD", "EUR", 2, 40);

        // ── Checkout Options ──────────────────────────────────────────────────
        createCheckoutOption(acmeMain,   "Card Payment",   PaymentMethod.CARD,          PaymentType.DEPOSIT, "USD", 0);
        createCheckoutOption(acmeMain,   "Bank Transfer",  PaymentMethod.BANK_TRANSFER, PaymentType.DEPOSIT, "USD", 1);
        createCheckoutOption(acmeMobile, "Card Payment",   PaymentMethod.CARD,          PaymentType.DEPOSIT, "USD", 0);
        createCheckoutOption(globalMain, "Card (EUR)",     PaymentMethod.CARD,          PaymentType.DEPOSIT, "EUR", 0);

        // ── API Keys ──────────────────────────────────────────────────────────
        createApiKey(acmeMain,   "Production Key");
        createApiKey(acmeMobile, "Mobile Integration Key");
        createApiKey(globalMain, "EU Production Key");

        log.info("Sample data seeded: 2 merchants, 2 providers, 3 terminals, 3 shops, 5 connectors, 4 checkout options, 3 API keys");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Merchant createMerchant(String name, String registryName, String country,
                                    String email, String websiteUrl, String mcc) {
        BusinessEntity be = businessEntityRepository.save(BusinessEntity.builder()
                .entityType(EntityType.MERCHANT)
                .name(name)
                .registrationFlow(RegistrationFlow.CORPORATE)
                .registryName(registryName)
                .country(country)
                .businessEmail(email)
                .baseCurrency("USD")
                .status(BusinessEntityStatus.ACTIVE)
                .build());
        return merchantRepository.save(Merchant.builder()
                .businessEntity(be)
                .websiteUrl(websiteUrl)
                .mcc(mcc)
                .build());
    }

    private Provider createProvider(String name, String registryName, String country,
                                    String email, ProviderType type, String brand, String code) {
        BusinessEntity be = businessEntityRepository.save(BusinessEntity.builder()
                .entityType(EntityType.PROVIDER)
                .name(name)
                .registrationFlow(RegistrationFlow.CORPORATE)
                .registryName(registryName)
                .country(country)
                .businessEmail(email)
                .baseCurrency("USD")
                .status(BusinessEntityStatus.ACTIVE)
                .build());
        return providerRepository.save(Provider.builder()
                .businessEntity(be)
                .providerType(type)
                .providerBrand(brand)
                .code(code)
                .build());
    }

    private PspTerminal createTerminal(Provider provider, String name, Map<String, Object> credentials) {
        return terminalRepository.save(PspTerminal.builder()
                .provider(provider)
                .name(name)
                .description("Sample terminal for development")
                .credentials(credentials)
                .status(PspTerminalStatus.ACTIVE)
                .build());
    }

    private Shop createShop(Merchant merchant, String name, String displayName,
                             String url, String country, String returnUrl, String webhookUrl) {
        String plainKey  = "sk_" + HexFormat.of().formatHex(randomBytes(32));
        String prefix    = plainKey.substring(0, 12);
        String encrypted = encryptionService.encrypt(plainKey);

        Shop shop = shopRepository.save(Shop.builder()
                .merchant(merchant)
                .name(name)
                .displayName(displayName)
                .url(url)
                .addressCountry(country)
                .returnUrl(returnUrl)
                .webhookUrl(webhookUrl)
                .signingKey(encrypted)
                .signingKeyPrefix(prefix)
                .status(ShopStatus.ACTIVE)
                .build());

        processingRepo.save(ShopProcessingSettings.defaultFor(shop));
        checkoutSettingsRepo.save(ShopCheckoutSettings.defaultFor(shop));
        return shop;
    }

    private void createConnector(Shop shop, PspTerminal terminal, String name,
                                  String paymentMethod, String currency, int priority, int weight) {
        connectorRepository.save(ShopConnector.builder()
                .shop(shop)
                .pspTerminal(terminal)
                .name(name)
                .paymentMethod(paymentMethod)
                .terminalCurrency(currency)
                .priority(priority)
                .weight(weight)
                .dpMinCommission(BigDecimal.ZERO)
                .dpCommissionPercent(new BigDecimal("0.025"))
                .wdMinCommission(BigDecimal.ZERO)
                .wdCommissionPercent(BigDecimal.ZERO)
                .status(ConnectorStatus.ACTIVE)
                .build());
    }

    private void createCheckoutOption(Shop shop, String name, PaymentMethod method,
                                       PaymentType type, String currency, int sortOrder) {
        checkoutOptionRepository.save(CheckoutOption.builder()
                .shop(shop)
                .name(name)
                .paymentMethod(method)
                .paymentType(type)
                .currency(currency)
                .minAmount(new BigDecimal("1.00"))
                .maxAmount(new BigDecimal("50000.00"))
                .defaultAmount(new BigDecimal("100.00"))
                .sortOrder(sortOrder)
                .status(CheckoutOptionStatus.ENABLED)
                .build());
    }

    private void createApiKey(Shop shop, String keyName) {
        String secretKey = "sk_" + HexFormat.of().formatHex(randomBytes(32));
        String publicKey = "pk_" + HexFormat.of().formatHex(randomBytes(32));
        String prefix    = secretKey.substring(0, 12);
        String suffix    = secretKey.substring(secretKey.length() - 4);
        apiKeyRepository.save(ShopApiKey.builder()
                .shop(shop)
                .name(keyName)
                .publicKey(publicKey)
                .keyPrefix(prefix)
                .keySuffix(suffix)
                .secretHash(sha256(secretKey))
                .status(ApiKeyStatus.ACTIVE)
                .build());
    }

    private byte[] randomBytes(int n) {
        byte[] b = new byte[n]; random.nextBytes(b); return b;
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(input.getBytes()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
