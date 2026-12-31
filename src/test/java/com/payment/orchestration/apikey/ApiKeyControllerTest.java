package com.payment.orchestration.apikey;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ApiKeyControllerTest extends BaseIntegrationTest {

    private String shopId;

    @BeforeEach
    void setUpData() throws Exception {
        MvcResult merchant = POST("/admin/merchants", merchantPayload("ApiKey Merchant")).andReturn();
        String merchantId = objectMapper.readTree(merchant.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult shop = POST("/admin/shops", Map.of("merchantId", merchantId, "name", "ApiKey Shop")).andReturn();
        shopId = objectMapper.readTree(shop.getResponse().getContentAsString())
                .path("data").path("id").asText();
    }

    @Test
    void createApiKey_showsSecretKeyOnce() throws Exception {
        POST("/admin/api-keys", Map.of("shopId", shopId, "name", "Production Key"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Production Key"))
                .andExpect(jsonPath("$.data.shopId").value(shopId))
                .andExpect(jsonPath("$.data.shopName").value("ApiKey Shop"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.secretKeyPlaintext").isNotEmpty())
                .andExpect(jsonPath("$.data.secretKeyPlaintext", startsWith("sk_")))
                .andExpect(jsonPath("$.data.secretKeyMasked", startsWith("****")));
    }

    @Test
    void createApiKey_plaintextKeyIs67CharsLong() throws Exception {
        MvcResult result = POST("/admin/api-keys", Map.of("shopId", shopId, "name", "Length Test")).andReturn();
        String plaintext = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("secretKeyPlaintext").asText();

        org.hamcrest.MatcherAssert.assertThat(plaintext.length(), is(67)); // "sk_" + 64 hex chars
    }

    @Test
    void listApiKeys_secretKeyIsNotReturned() throws Exception {
        POST("/admin/api-keys", Map.of("shopId", shopId, "name", "Masked Key"));

        GET("/admin/api-keys?shopId=" + shopId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].secretKeyPlaintext").doesNotExist())
                .andExpect(jsonPath("$.data.content[0].secretKeyMasked").isNotEmpty());
    }

    @Test
    void getApiKeyById_secretKeyIsNotReturned() throws Exception {
        MvcResult create = POST("/admin/api-keys", Map.of("shopId", shopId, "name", "Detail Key")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/admin/api-keys/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.secretKeyPlaintext").doesNotExist())
                .andExpect(jsonPath("$.data.secretKeyMasked", startsWith("****")));
    }

    @Test
    void createApiKey_withNonExistentShop_returnsNotFound() throws Exception {
        POST("/admin/api-keys", Map.of("shopId", "00000000-0000-0000-0000-000000000000", "name", "Bad Key"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("SHOP_001"));
    }

    @Test
    void disableApiKey_succeeds() throws Exception {
        MvcResult create = POST("/admin/api-keys", Map.of("shopId", shopId, "name", "Disable Me")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/api-keys/" + id + "/status", Map.of("status", "DISABLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));
    }

    @Test
    void enableApiKey_afterDisabling_succeeds() throws Exception {
        MvcResult create = POST("/admin/api-keys", Map.of("shopId", shopId, "name", "Toggle Key")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/api-keys/" + id + "/status", Map.of("status", "DISABLED"));
        PATCH("/admin/api-keys/" + id + "/status", Map.of("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void multipleKeysForSameShop_allHaveUniqueHashes() throws Exception {
        MvcResult k1 = POST("/admin/api-keys", Map.of("shopId", shopId, "name", "Key 1")).andReturn();
        MvcResult k2 = POST("/admin/api-keys", Map.of("shopId", shopId, "name", "Key 2")).andReturn();

        String secret1 = objectMapper.readTree(k1.getResponse().getContentAsString())
                .path("data").path("secretKeyPlaintext").asText();
        String secret2 = objectMapper.readTree(k2.getResponse().getContentAsString())
                .path("data").path("secretKeyPlaintext").asText();

        org.hamcrest.MatcherAssert.assertThat(secret1, not(secret2));
    }
}
