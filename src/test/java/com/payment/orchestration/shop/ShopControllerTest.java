package com.payment.orchestration.shop;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ShopControllerTest extends BaseIntegrationTest {

    private String createMerchant() throws Exception {
        MvcResult r = POST("/api/merchants", merchantPayload("Shop Merchant")).andReturn();
        return objectMapper.readTree(r.getResponse().getContentAsString()).path("data").path("id").asText();
    }

    private Map<String, Object> shopPayload(String merchantId, String name) {
        return Map.of("merchantId", merchantId, "name", name, "url", "https://shop.test");
    }

    @Test
    void createShop_returnsCreatedWithSigningKey() throws Exception {
        String merchantId = createMerchant();

        POST("/api/shops", shopPayload(merchantId, "My Shop"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("My Shop"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.signingKeyPlaintext").isNotEmpty())
                .andExpect(jsonPath("$.data.signingKeyMasked").isNotEmpty())
                .andExpect(jsonPath("$.data.signingKeyPlaintext", startsWith("sk_")));
    }

    @Test
    void createShop_autoCreatesProcessingAndCheckoutSettings() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/api/shops", shopPayload(merchantId, "Settings Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/api/shops/" + id + "/processing-settings")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.defaultCurrency").value("USD"))
                .andExpect(jsonPath("$.data.captureMode").value("AUTO"))
                .andExpect(jsonPath("$.data.retryAttempts").value(3));

        GET("/api/shops/" + id + "/checkout-settings")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.defaultLanguage").value("en"))
                .andExpect(jsonPath("$.data.allowedPaymentMethods", hasItem("CARD")));
    }

    @Test
    void createShop_withNonExistentMerchant_returnsNotFound() throws Exception {
        POST("/api/shops", shopPayload("00000000-0000-0000-0000-000000000000", "Bad Shop"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("MERCHANT_001"));
    }

    @Test
    void listShops_filteredByMerchant_returnsCorrect() throws Exception {
        String m1 = createMerchant();
        MvcResult r2 = POST("/api/merchants", merchantPayload("Merchant 2")).andReturn();
        String m2 = objectMapper.readTree(r2.getResponse().getContentAsString()).path("data").path("id").asText();

        POST("/api/shops", shopPayload(m1, "Shop M1"));
        POST("/api/shops", shopPayload(m2, "Shop M2"));

        GET("/api/shops?merchantId=" + m1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].name").value("Shop M1"));
    }

    @Test
    void getShopById_signingKeyIsMasked() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/api/shops", shopPayload(merchantId, "Masked Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/api/shops/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.signingKeyPlaintext").doesNotExist())
                .andExpect(jsonPath("$.data.signingKeyMasked", endsWith("****")));
    }

    @Test
    void updateShop_changesNameAndUrl() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/api/shops", shopPayload(merchantId, "Old Name")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/api/shops/" + id, Map.of("name", "New Name", "url", "https://new.shop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("New Name"))
                .andExpect(jsonPath("$.data.url").value("https://new.shop"));
    }

    @Test
    void updateShopStatus_toDisabled_succeeds() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/api/shops", shopPayload(merchantId, "Status Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/api/shops/" + id + "/status", Map.of("status", "DISABLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));
    }

    @Test
    void regenerateSigningKey_returnsNewPlaintextKey() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/api/shops", shopPayload(merchantId, "Regen Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        String oldMasked = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("signingKeyMasked").asText();

        MvcResult regen = POST("/api/shops/" + id + "/signing-key/regenerate", null).andReturn();
        String newPlaintext = objectMapper.readTree(regen.getResponse().getContentAsString())
                .path("data").path("signingKeyPlaintext").asText();

        assertThat(newPlaintext, startsWith("sk_"));
        assertThat(newPlaintext.length(), is(67));
    }

    @Test
    void updateProcessingSettings_persistsChanges() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/api/shops", shopPayload(merchantId, "Processing Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/api/shops/" + id + "/processing-settings", Map.of(
                "defaultCurrency", "EUR",
                "captureMode", "MANUAL",
                "threeDsEnabled", true,
                "retryEnabled", true,
                "retryAttempts", 5
        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.defaultCurrency").value("EUR"))
                .andExpect(jsonPath("$.data.captureMode").value("MANUAL"))
                .andExpect(jsonPath("$.data.threeDsEnabled").value(true))
                .andExpect(jsonPath("$.data.retryAttempts").value(5));
    }

    @Test
    void updateCheckoutSettings_persistsChanges() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/api/shops", shopPayload(merchantId, "Checkout Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/api/shops/" + id + "/checkout-settings", Map.of(
                "allowedPaymentMethods", java.util.List.of("CARD", "BANK_TRANSFER"),
                "defaultLanguage", "az",
                "webhookUrl", "https://webhook.test/notify"
        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.defaultLanguage").value("az"))
                .andExpect(jsonPath("$.data.allowedPaymentMethods", hasItems("CARD", "BANK_TRANSFER")))
                .andExpect(jsonPath("$.data.webhookUrl").value("https://webhook.test/notify"));
    }

    private <T> org.hamcrest.Matcher<T> startsWith(String prefix) {
        return org.hamcrest.Matchers.startsWith(prefix);
    }

    private <T> org.hamcrest.Matcher<T> assertThat(T actual, org.hamcrest.Matcher<T> matcher) {
        org.hamcrest.MatcherAssert.assertThat(actual, matcher);
        return matcher;
    }
}
