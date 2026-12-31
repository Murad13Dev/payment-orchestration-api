package com.payment.orchestration.provider;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProviderControllerTest extends BaseIntegrationTest {

    @Test
    void createProvider_withValidData_returnsCreated() throws Exception {
        POST("/admin/providers", providerPayload("Stripe PSP"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Stripe PSP"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void listProviders_returnsPagedResults() throws Exception {
        POST("/admin/providers", providerPayload("Provider A"));
        POST("/admin/providers", providerPayload("Provider B"));

        GET("/admin/providers")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(greaterThanOrEqualTo(2)));
    }

    @Test
    void getProviderById_withValidId_returnsProvider() throws Exception {
        MvcResult create = POST("/admin/providers", providerPayload("Get Provider")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/admin/providers/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Get Provider"));
    }

    @Test
    void getProviderById_nonExistent_returnsNotFound() throws Exception {
        GET("/admin/providers/00000000-0000-0000-0000-000000000000")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("PROVIDER_001"));
    }

    @Test
    void updateProviderStatus_succeeds() throws Exception {
        MvcResult create = POST("/admin/providers", providerPayload("Toggle Provider")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/providers/" + id + "/status", java.util.Map.of("status", "DISABLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));
    }
}
