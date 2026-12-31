package com.payment.orchestration.shop;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ShopControllerTest extends BaseIntegrationTest {

    private String createMerchant() throws Exception {
        MvcResult r = POST("/admin/merchants", merchantPayload("Shop Merchant")).andReturn();
        return objectMapper.readTree(r.getResponse().getContentAsString()).path("data").path("id").asText();
    }

    private Map<String, Object> shopPayload(String merchantId, String name) {
        return Map.of("merchantId", merchantId, "name", name, "url", "https://shop.test");
    }

    @Test
    void createShop_returnsCreatedWithSigningKey() throws Exception {
        String merchantId = createMerchant();

        POST("/admin/shops", shopPayload(merchantId, "My Shop"))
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
        MvcResult create = POST("/admin/shops", shopPayload(merchantId, "Settings Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/admin/shops/" + id + "/processing-settings")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.acceptCardData").value(false))
                .andExpect(jsonPath("$.data.terminalViaApi").value(false))
                .andExpect(jsonPath("$.data.terminalAmountViaApi").value(false));

        GET("/admin/shops/" + id + "/checkout-settings")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.checkoutTimeoutMinutes").value(30))
                .andExpect(jsonPath("$.data.checkoutThemeCode").value("default"));
    }

    @Test
    void createShop_withNonExistentMerchant_returnsNotFound() throws Exception {
        POST("/admin/shops", shopPayload("00000000-0000-0000-0000-000000000000", "Bad Shop"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("MERCHANT_001"));
    }

    @Test
    void listShops_filteredByMerchant_returnsCorrect() throws Exception {
        String m1 = createMerchant();
        MvcResult r2 = POST("/admin/merchants", merchantPayload("Merchant 2")).andReturn();
        String m2 = objectMapper.readTree(r2.getResponse().getContentAsString()).path("data").path("id").asText();

        POST("/admin/shops", shopPayload(m1, "Shop M1"));
        POST("/admin/shops", shopPayload(m2, "Shop M2"));

        GET("/admin/shops?merchantId=" + m1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].name").value("Shop M1"));
    }

    @Test
    void getShopById_signingKeyIsMasked() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/admin/shops", shopPayload(merchantId, "Masked Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/admin/shops/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.signingKeyPlaintext").doesNotExist())
                .andExpect(jsonPath("$.data.signingKeyMasked", endsWith("****")));
    }

    @Test
    void updateShop_changesNameAndUrl() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/admin/shops", shopPayload(merchantId, "Old Name")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/shops/" + id, Map.of("name", "New Name", "url", "https://new.shop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("New Name"))
                .andExpect(jsonPath("$.data.url").value("https://new.shop"));
    }

    @Test
    void updateShopStatus_toInactive_succeeds() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/admin/shops", shopPayload(merchantId, "Status Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/shops/" + id + "/status", Map.of("status", "INACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
    }

    @Test
    void regenerateSigningKey_returnsNewPlaintextKey() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/admin/shops", shopPayload(merchantId, "Regen Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult regen = POST("/admin/shops/" + id + "/signing-key/regenerate", null).andReturn();
        String newPlaintext = objectMapper.readTree(regen.getResponse().getContentAsString())
                .path("data").path("signingKeyPlaintext").asText();

        assertThat(newPlaintext, startsWith("sk_"));
        assertThat(newPlaintext.length(), is(67));
    }

    @Test
    void updateProcessingSettings_persistsChanges() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/admin/shops", shopPayload(merchantId, "Processing Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/shops/" + id + "/processing-settings", Map.of(
                "acceptCardData", false,
                "terminalViaApi", true,
                "terminalAmountViaApi", true
        )).andExpect(status().isOk());

        GET("/admin/shops/" + id + "/processing-settings")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.acceptCardData").value(false))
                .andExpect(jsonPath("$.data.terminalViaApi").value(true))
                .andExpect(jsonPath("$.data.terminalAmountViaApi").value(true));
    }

    @Test
    void updateCheckoutSettings_persistsChanges() throws Exception {
        String merchantId = createMerchant();
        MvcResult create = POST("/admin/shops", shopPayload(merchantId, "Checkout Shop")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/shops/" + id + "/checkout-settings", Map.of(
                "showDeclineReason", true,
                "checkoutTimeoutMinutes", 45,
                "inProgressTimeoutSec", 120,
                "cascadingConfirmationTimeoutSec", 20,
                "resultPageRedirectTimeoutSec", 10,
                "checkoutThemeCode", "dark"
        )).andExpect(status().isOk());

        GET("/admin/shops/" + id + "/checkout-settings")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.showDeclineReason").value(true))
                .andExpect(jsonPath("$.data.checkoutTimeoutMinutes").value(45))
                .andExpect(jsonPath("$.data.checkoutThemeCode").value("dark"));
    }
}
