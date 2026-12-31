package com.payment.orchestration.merchant;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MerchantControllerTest extends BaseIntegrationTest {

    @Test
    void createMerchant_withValidData_returnsCreated() throws Exception {
        POST("/admin/merchants", merchantPayload("Acme Corp"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").isNotEmpty())
                .andExpect(jsonPath("$.data.name").value("Acme Corp"))
                .andExpect(jsonPath("$.data.country").value("US"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void createMerchant_withMissingName_returnsBadRequest() throws Exception {
        POST("/admin/merchants", Map.of("registrationFlow", "CORPORATE", "registryName", "Test Ltd",
                "country", "US", "contactEmail", "test@test.com"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("COMMON_003"))
                .andExpect(jsonPath("$.data.name").exists());
    }

    @Test
    void createMerchant_withInvalidEmail_returnsBadRequest() throws Exception {
        POST("/admin/merchants", Map.of("name", "Test", "registrationFlow", "CORPORATE", "registryName", "Test Ltd",
                "country", "US", "contactEmail", "not-an-email"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.contactEmail").exists());
    }

    @Test
    void createMerchant_withInvalidCountryCode_returnsBadRequest() throws Exception {
        POST("/admin/merchants", Map.of("name", "Test", "registrationFlow", "CORPORATE", "registryName", "Test Ltd",
                "country", "USA", "contactEmail", "test@test.com"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.country").exists());
    }

    @Test
    void listMerchants_returnsPagedResults() throws Exception {
        POST("/admin/merchants", merchantPayload("Merchant One"));
        POST("/admin/merchants", merchantPayload("Merchant Two"));

        GET("/admin/merchants")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.totalElements").value(2));
    }

    @Test
    void listMerchants_withStatusFilter_returnsFiltered() throws Exception {
        MvcResult result = POST("/admin/merchants", merchantPayload("Filter Test")).andReturn();
        String id = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/merchants/" + id + "/status", Map.of("status", "DISABLED"));

        GET("/admin/merchants?status=ACTIVE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[*].status", everyItem(is("ACTIVE"))));
    }

    @Test
    void getMerchantById_withValidId_returnsMerchant() throws Exception {
        MvcResult create = POST("/admin/merchants", merchantPayload("Get Test")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/admin/merchants/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(id))
                .andExpect(jsonPath("$.data.name").value("Get Test"));
    }

    @Test
    void getMerchantById_withNonExistentId_returnsNotFound() throws Exception {
        GET("/admin/merchants/00000000-0000-0000-0000-000000000000")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("MERCHANT_001"));
    }

    @Test
    void updateMerchantStatus_toDisabled_succeeds() throws Exception {
        MvcResult create = POST("/admin/merchants", merchantPayload("Status Test")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/merchants/" + id + "/status", Map.of("status", "DISABLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));
    }

    @Test
    void updateMerchantStatus_withInvalidStatus_returnsBadRequest() throws Exception {
        MvcResult create = POST("/admin/merchants", merchantPayload("Bad Status")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/merchants/" + id + "/status", Map.of("status", "INVALID"))
                .andExpect(status().isBadRequest());
    }
}
