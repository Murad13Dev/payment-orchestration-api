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
        MvcResult merchant = POST("/admin/merchants", merchantPayload("Connector Merchant")).andReturn();
        String merchantId = objectMapper.readTree(merchant.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult shop = POST("/admin/shops", Map.of("merchantId", merchantId, "name", "Connector Shop")).andReturn();
        shopId = objectMapper.readTree(shop.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult provider = POST("/admin/providers", providerPayload("Connector Provider")).andReturn();
        String providerId = objectMapper.readTree(provider.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult terminal = POST("/admin/terminals", Map.of(
                "providerId", providerId, "providerBrand", "Test Brand", "name", "Test Terminal", "status", "ACTIVE",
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
        POST("/admin/connectors", connectorPayload("Primary Connector"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Primary Connector"))
                .andExpect(jsonPath("$.data.shopId").value(shopId))
                .andExpect(jsonPath("$.data.shopName").value("Connector Shop"))
                .andExpect(jsonPath("$.data.pspTerminalId").value(terminalId))
                .andExpect(jsonPath("$.data.priority").value(1))
                .andExpect(jsonPath("$.data.weight").value(100))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void createConnector_withNonExistentShop_returnsNotFound() throws Exception {
        POST("/admin/connectors", Map.of(
                "shopId", "00000000-0000-0000-0000-000000000000",
                "pspTerminalId", terminalId, "name", "Bad", "priority", 1, "weight", 100
        ))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("SHOP_001"));
    }

    @Test
    void listConnectors_filteredByShop_returnsCorrect() throws Exception {
        POST("/admin/connectors", connectorPayload("C1"));
        POST("/admin/connectors", connectorPayload("C2"));

        GET("/admin/connectors?shopId=" + shopId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)));
    }

    @Test
    void getConnectorById_includesFilters() throws Exception {
        MvcResult create = POST("/admin/connectors", connectorPayload("Filter Connector")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PUT("/admin/connectors/" + id + "/filters", Map.of("filters", List.of(
                Map.of("filterType", "CURRENCY", "filterValue", "USD"),
                Map.of("filterType", "COUNTRY", "filterValue", "US")
        )));

        GET("/admin/connectors/" + id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.filters", hasSize(2)))
                .andExpect(jsonPath("$.data.filters[*].filterType", hasItems("CURRENCY", "COUNTRY")));
    }

    @Test
    void updateFilters_replacesExistingFilters() throws Exception {
        MvcResult create = POST("/admin/connectors", connectorPayload("Replace Filters")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PUT("/admin/connectors/" + id + "/filters", Map.of("filters", List.of(
                Map.of("filterType", "CURRENCY", "filterValue", "USD"),
                Map.of("filterType", "CURRENCY", "filterValue", "EUR")
        )));

        // Now replace with single filter
        PUT("/admin/connectors/" + id + "/filters", Map.of("filters", List.of(
                Map.of("filterType", "PAYMENT_METHOD", "filterValue", "CARD")
        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.filters", hasSize(1)))
                .andExpect(jsonPath("$.data.filters[0].filterType").value("PAYMENT_METHOD"));
    }

    @Test
    void updateFilters_withEmptyList_clearsAllFilters() throws Exception {
        MvcResult create = POST("/admin/connectors", connectorPayload("Clear Filters")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PUT("/admin/connectors/" + id + "/filters", Map.of("filters", List.of()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.filters", hasSize(0)));
    }

    @Test
    void updateConnectorStatus_toDisabled_succeeds() throws Exception {
        MvcResult create = POST("/admin/connectors", connectorPayload("Status Connector")).andReturn();
        String id = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/admin/connectors/" + id + "/status", Map.of("status", "DISABLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISABLED"));
    }

    @Test
    void checkoutOption_keepsLinkedConnector_andRejectsConnectorOfAnotherShop() throws Exception {
        MvcResult create = POST("/admin/connectors", connectorPayload("Linked Connector")).andReturn();
        String connectorId = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        POST("/admin/checkout-options", Map.of("shopId", shopId, "name", "Card", "paymentMethod", "CARD",
                "paymentType", "DEPOSIT", "connectorId", connectorId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.connectorId").value(connectorId));

        MvcResult merchant = POST("/admin/merchants", merchantPayload("Other Merchant")).andReturn();
        String otherMerchantId = objectMapper.readTree(merchant.getResponse().getContentAsString())
                .path("data").path("id").asText();
        MvcResult shop = POST("/admin/shops", Map.of("merchantId", otherMerchantId, "name", "Other Shop")).andReturn();
        String otherShopId = objectMapper.readTree(shop.getResponse().getContentAsString())
                .path("data").path("id").asText();

        POST("/admin/checkout-options", Map.of("shopId", otherShopId, "name", "Card", "paymentMethod", "CARD",
                "paymentType", "DEPOSIT", "connectorId", connectorId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("CONNECTOR_001"));
    }
}
