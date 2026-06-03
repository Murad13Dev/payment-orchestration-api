package com.payment.orchestration.provider;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProviderControllerTest extends BaseIntegrationTest {

    @Test
    void createProvider_withValidData_returnsCreated() throws Exception {
        POST("/api/providers", providerPayload("Stripe PSP"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Stripe PSP"))
                .andExpect(jsonPath("$.data.providerType").value("PSP"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void createProvider_withMissingProviderType_returnsBadRequest() throws Exception {
        POST("/api/providers", Map.of("name", "Test", "country", "US", "contactEmail", "t@t.com"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listProviders_returnsPagedResults() throws Exception {
        POST("/api/providers", providerPayload("Provider A"));
        POST("/api/providers", providerPayload("Provider B"));

        GET("/api/providers")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(greaterThanOrEqualTo(2)));
    }

    @Test
    void listProviders_filteredByType_returnsCorrect() throws Exception {
        POST("/api/providers", Map.of("name", "Bank One", "country", "US",
                "contactEmail", "bank@test.com", "providerType", "BANK"));
        POST("/api/providers", providerPayload("PSP One"));

        GET("/api/providers?type=BANK")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[*].providerType", everyItem(is("BANK"))));
    }

    @Test
    void getProviderById_withValidId_returnsProvider() throws Exception {
        MvcResult create = POST("/api/providers", providerPayload("Get Provider")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/api/providers/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Get Provider"));
    }

    @Test
    void getProviderById_nonExistent_returnsNotFound() throws Exception {
        GET("/api/providers/00000000-0000-0000-0000-000000000000")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("PROVIDER_001"));
    }

    @Test
    void updateProviderStatus_succeeds() throws Exception {
        MvcResult create = POST("/api/providers", providerPayload("Toggle Provider")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/api/providers/" + id + "/status", Map.of("status", "DISABLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));
    }
}
