package com.payment.orchestration.checkoutoption;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CheckoutOptionControllerTest extends BaseIntegrationTest {

    private String shopId;

    @BeforeEach
    void setUpData() throws Exception {
        MvcResult merchant = POST("/admin/merchants", merchantPayload("Option Merchant")).andReturn();
        String merchantId = objectMapper.readTree(merchant.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult shop = POST("/admin/shops", Map.of("merchantId", merchantId, "name", "Option Shop")).andReturn();
        shopId = objectMapper.readTree(shop.getResponse().getContentAsString())
                .path("data").path("id").asText();
    }

    private Map<String, Object> optionPayload(String name, String paymentMethod) {
        return Map.of("shopId", shopId, "name", name, "paymentMethod", paymentMethod,
                "paymentType", "DEPOSIT", "sortOrder", 0);
    }

    @Test
    void createCheckoutOption_withValidData_returnsCreated() throws Exception {
        POST("/admin/checkout-options", optionPayload("Pay by Card", "CARD"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Pay by Card"))
                .andExpect(jsonPath("$.data.paymentMethod").value("CARD"))
                .andExpect(jsonPath("$.data.status").value("ENABLED"))
                .andExpect(jsonPath("$.data.shopId").value(shopId))
                .andExpect(jsonPath("$.data.shopName").value("Option Shop"));
    }

    @Test
    void createCheckoutOption_withInvalidPaymentMethod_returnsBadRequest() throws Exception {
        POST("/admin/checkout-options", optionPayload("T", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createCheckoutOption_withNonExistentShop_returnsNotFound() throws Exception {
        POST("/admin/checkout-options", Map.of(
                "shopId", "00000000-0000-0000-0000-000000000000",
                "name", "T", "paymentMethod", "CARD", "paymentType", "DEPOSIT"
        ))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("SHOP_001"));
    }

    @Test
    void listCheckoutOptions_filteredByShop_returnsOrderedBySortOrder() throws Exception {
        POST("/admin/checkout-options", Map.of("shopId", shopId, "name", "Card", "paymentMethod", "CARD", "paymentType", "DEPOSIT", "sortOrder", 2));
        POST("/admin/checkout-options", Map.of("shopId", shopId, "name", "Bank", "paymentMethod", "BANK_TRANSFER", "paymentType", "DEPOSIT", "sortOrder", 1));

        GET("/admin/checkout-options?shopId=" + shopId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.content[0].name").value("Bank")); // sortOrder 1 first
    }

    @Test
    void getCheckoutOptionById_includesAdditionalFields() throws Exception {
        MvcResult create = POST("/admin/checkout-options", optionPayload("Card Option", "CARD")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PUT("/admin/checkout-options/" + id + "/additional-fields", Map.of("fields", List.of(
                Map.of("fieldType", "BILLING_POSTAL_CODE", "required", true, "sortOrder", 0)
        )));

        GET("/admin/checkout-options/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.additionalFields", hasSize(1)))
                .andExpect(jsonPath("$.data.additionalFields[0].fieldType").value("BILLING_POSTAL_CODE"))
                .andExpect(jsonPath("$.data.additionalFields[0].required").value(true));
    }

    @Test
    void updateAdditionalFields_replacesExistingFields() throws Exception {
        MvcResult create = POST("/admin/checkout-options", optionPayload("Replace Fields", "CARD")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PUT("/admin/checkout-options/" + id + "/additional-fields", Map.of("fields", List.of(
                Map.of("fieldType", "BILLING_POSTAL_CODE", "required", false, "sortOrder", 0),
                Map.of("fieldType", "BILLING_CITY", "required", false, "sortOrder", 1)
        )));

        // Replace with just one field
        PUT("/admin/checkout-options/" + id + "/additional-fields", Map.of("fields", List.of(
                Map.of("fieldType", "BILLING_COUNTRY", "required", true, "sortOrder", 0)
        )))
                .andExpect(jsonPath("$.data.additionalFields", hasSize(1)))
                .andExpect(jsonPath("$.data.additionalFields[0].fieldType").value("BILLING_COUNTRY"));
    }

    @Test
    void updateCheckoutOptionStatus_toDisabled_succeeds() throws Exception {
        MvcResult create = POST("/admin/checkout-options", optionPayload("Disable Me", "WALLET")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/checkout-options/" + id + "/status", Map.of("status", "DISABLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));
    }

    @Test
    void updateCheckoutOption_changesNameAndSortOrder() throws Exception {
        MvcResult create = POST("/admin/checkout-options", optionPayload("Old Name", "CARD")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/checkout-options/" + id, Map.of("name", "New Name", "sortOrder", 5))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("New Name"))
                .andExpect(jsonPath("$.data.sortOrder").value(5));
    }
}
