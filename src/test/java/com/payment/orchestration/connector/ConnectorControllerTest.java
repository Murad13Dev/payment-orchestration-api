package com.payment.orchestration.connector;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ConnectorControllerTest extends BaseIntegrationTest {

    private String shopId;
    private String terminalId;

    @BeforeEach
    void setUpData() throws Exception {
        MvcResult merchant = POST("/api/merchants", merchantPayload("Connector Merchant")).andReturn();
        String merchantId = objectMapper.readTree(merchant.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult shop = POST("/api/shops", Map.of("merchantId", merchantId, "name", "Connector Shop")).andReturn();
        shopId = objectMapper.readTree(shop.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult provider = POST("/api/providers", providerPayload("Connector Provider")).andReturn();
        String providerId = objectMapper.readTree(provider.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult terminal = POST("/api/terminals", Map.of(
                "providerId", providerId, "name", "Test Terminal",
                "credentials", Map.of("key", "val")
        )).andReturn();
        terminalId = objectMapper.readTree(terminal.getResponse().getContentAsString())
                .path("data").path("id").asText();
    }

    private Map<String, Object> connectorPayload(String name) {
        return Map.of("shopId", shopId, "pspTerminalId", terminalId, "name", name, "priority", 1, "weight", 100);
    }

    @Test
    void createConnector_withValidData_returnsCreated() throws Exception {
        POST("/api/connectors", connectorPayload("Primary Connector"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Primary Connector"))
                .andExpect(jsonPath("$.data.shopId").value(shopId))
                .andExpect(jsonPath("$.data.pspTerminalId").value(terminalId))
                .andExpect(jsonPath("$.data.priority").value(1))
                .andExpect(jsonPath("$.data.weight").value(100))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void createConnector_withNonExistentShop_returnsNotFound() throws Exception {
        POST("/api/connectors", Map.of(
                "shopId", "00000000-0000-0000-0000-000000000000",
                "pspTerminalId", terminalId, "name", "Bad", "priority", 1, "weight", 100
        ))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("SHOP_001"));
    }

    @Test
    void listConnectors_filteredByShop_returnsCorrect() throws Exception {
        POST("/api/connectors", connectorPayload("C1"));
        POST("/api/connectors", connectorPayload("C2"));

        GET("/api/connectors?shopId=" + shopId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)));
    }

    @Test
    void getConnectorById_includesFilters() throws Exception {
        MvcResult create = POST("/api/connectors", connectorPayload("Filter Connector")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PUT("/api/connectors/" + id + "/filters", Map.of("filters", List.of(
                Map.of("filterType", "CURRENCY", "filterValue", "USD"),
                Map.of("filterType", "COUNTRY", "filterValue", "US")
        )));

        GET("/api/connectors/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.filters", hasSize(2)))
                .andExpect(jsonPath("$.data.filters[*].filterType", hasItems("CURRENCY", "COUNTRY")));
    }

    @Test
    void updateFilters_replacesExistingFilters() throws Exception {
        MvcResult create = POST("/api/connectors", connectorPayload("Replace Filters")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PUT("/api/connectors/" + id + "/filters", Map.of("filters", List.of(
                Map.of("filterType", "CURRENCY", "filterValue", "USD"),
                Map.of("filterType", "CURRENCY", "filterValue", "EUR")
        )));

        // Now replace with single filter
        PUT("/api/connectors/" + id + "/filters", Map.of("filters", List.of(
                Map.of("filterType", "PAYMENT_METHOD", "filterValue", "CARD")
        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.filters", hasSize(1)))
                .andExpect(jsonPath("$.data.filters[0].filterType").value("PAYMENT_METHOD"));
    }

    @Test
    void updateFilters_withEmptyList_clearsAllFilters() throws Exception {
        MvcResult create = POST("/api/connectors", connectorPayload("Clear Filters")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PUT("/api/connectors/" + id + "/filters", Map.of("filters", List.of()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.filters", hasSize(0)));
    }

    @Test
    void updateConnectorStatus_toDisabled_succeeds() throws Exception {
        MvcResult create = POST("/api/connectors", connectorPayload("Status Connector")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/api/connectors/" + id + "/status", Map.of("status", "DISABLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));
    }
}
