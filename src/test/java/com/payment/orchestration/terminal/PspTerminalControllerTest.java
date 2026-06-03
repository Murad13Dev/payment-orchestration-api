package com.payment.orchestration.terminal;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PspTerminalControllerTest extends BaseIntegrationTest {

    private String createProvider() throws Exception {
        MvcResult r = POST("/api/providers", providerPayload("Test Provider")).andReturn();
        return objectMapper.readTree(r.getResponse().getContentAsString()).path("data").path("id").asText();
    }

    private Map<String, Object> terminalPayload(String providerId, String name) {
        return Map.of(
                "providerId", providerId,
                "name", name,
                "description", "Test terminal",
                "credentials", Map.of("apiKey", "test-key", "merchantId", "mid-123")
        );
    }

    @Test
    void createTerminal_withValidProvider_returnsCreated() throws Exception {
        String providerId = createProvider();

        POST("/api/terminals", terminalPayload(providerId, "Main Terminal"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Main Terminal"))
                .andExpect(jsonPath("$.data.providerId").value(providerId))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.credentials").exists());
    }

    @Test
    void createTerminal_withNonExistentProvider_returnsNotFound() throws Exception {
        POST("/api/terminals", terminalPayload("00000000-0000-0000-0000-000000000000", "T"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("PROVIDER_001"));
    }

    @Test
    void createTerminal_withEmptyCredentials_returnsBadRequest() throws Exception {
        String providerId = createProvider();
        POST("/api/terminals", Map.of("providerId", providerId, "name", "T", "credentials", Map.of()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listTerminals_filteredByProvider_returnsCorrect() throws Exception {
        String p1 = createProvider();
        MvcResult r2 = POST("/api/providers", providerPayload("Provider 2")).andReturn();
        String p2 = objectMapper.readTree(r2.getResponse().getContentAsString()).path("data").path("id").asText();

        POST("/api/terminals", terminalPayload(p1, "T1 for P1"));
        POST("/api/terminals", terminalPayload(p2, "T1 for P2"));

        GET("/api/terminals?providerId=" + p1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].providerId").value(p1));
    }

    @Test
    void getTerminalById_returnCredentials() throws Exception {
        String providerId = createProvider();
        MvcResult create = POST("/api/terminals", terminalPayload(providerId, "Detail T")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/api/terminals/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.credentials").exists())
                .andExpect(jsonPath("$.data.credentials.apiKey").value("test-key"));
    }

    @Test
    void listTerminals_credentialsAreHidden() throws Exception {
        String providerId = createProvider();
        POST("/api/terminals", terminalPayload(providerId, "List T"));

        GET("/api/terminals")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].credentials").doesNotExist());
    }

    @Test
    void updateTerminalStatus_toDisabled_succeeds() throws Exception {
        String providerId = createProvider();
        MvcResult create = POST("/api/terminals", terminalPayload(providerId, "Status T")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/api/terminals/" + id + "/status", Map.of("status", "DISABLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));
    }
}
