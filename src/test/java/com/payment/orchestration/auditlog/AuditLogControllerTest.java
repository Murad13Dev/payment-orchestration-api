package com.payment.orchestration.auditlog;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuditLogControllerTest extends BaseIntegrationTest {

    @Test
    void listAuditLogs_afterLogin_containsLoginEvent() throws Exception {
        // Perform a login which generates an audit log
        POST_NOAUTH("/api/auth/login",
                Map.of("email", "admin@payment.com", "password", "Admin@123456!"));

        GET("/api/audit-logs?action=LOGIN")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data.content[0].action").value("LOGIN"))
                .andExpect(jsonPath("$.data.content[0].entityType").value("ADMIN_USER"))
                .andExpect(jsonPath("$.data.content[0].actorEmail").value("admin@payment.com"));
    }

    @Test
    void listAuditLogs_afterMerchantCreated_containsCreateEvent() throws Exception {
        MvcResult result = POST("/api/merchants", merchantPayload("Audit Merchant")).andReturn();
        String merchantId = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/api/audit-logs?entityType=MERCHANT&action=CREATE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data.content[0].action").value("CREATE"))
                .andExpect(jsonPath("$.data.content[0].entityType").value("MERCHANT"))
                .andExpect(jsonPath("$.data.content[0].entityId").value(merchantId));
    }

    @Test
    void listAuditLogs_afterStatusChange_containsStatusChangedEvent() throws Exception {
        MvcResult create = POST("/api/merchants", merchantPayload("Status Merchant")).andReturn();
        String merchantId = objectMapper.readTree(create.getResponse().getContentAsString())
                .path("data").path("id").asText();

        PATCH("/api/merchants/" + merchantId + "/status", Map.of("status", "DISABLED"));

        GET("/api/audit-logs?entityType=MERCHANT&action=STATUS_CHANGED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].action").value("STATUS_CHANGED"))
                .andExpect(jsonPath("$.data.content[0].description", containsString("DISABLED")));
    }

    @Test
    void listAuditLogs_filteredByEntityId_returnsCorrectLogs() throws Exception {
        MvcResult m1 = POST("/api/merchants", merchantPayload("Merchant A")).andReturn();
        MvcResult m2 = POST("/api/merchants", merchantPayload("Merchant B")).andReturn();
        String m1Id = objectMapper.readTree(m1.getResponse().getContentAsString())
                .path("data").path("id").asText();

        GET("/api/audit-logs?entityId=" + m1Id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[*].entityId", everyItem(is(m1Id))));
    }

    @Test
    void listAuditLogs_pagination_works() throws Exception {
        // Create several entities to generate logs
        for (int i = 0; i < 5; i++) {
            POST("/api/merchants", merchantPayload("Paged Merchant " + i));
        }

        GET("/api/audit-logs?page=0&size=3")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.size").value(3))
                .andExpect(jsonPath("$.data.totalElements").value(greaterThanOrEqualTo(5)));
    }

    @Test
    void listAuditLogs_afterSigningKeyRegenerated_containsEvent() throws Exception {
        MvcResult merchant = POST("/api/merchants", merchantPayload("Key Merchant")).andReturn();
        String merchantId = objectMapper.readTree(merchant.getResponse().getContentAsString())
                .path("data").path("id").asText();

        MvcResult shop = POST("/api/shops", Map.of("merchantId", merchantId, "name", "Key Shop")).andReturn();
        String shopId = objectMapper.readTree(shop.getResponse().getContentAsString())
                .path("data").path("id").asText();

        POST("/api/shops/" + shopId + "/signing-key/regenerate", null);

        GET("/api/audit-logs?entityType=SHOP&action=SIGNING_KEY_REGENERATED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data.content[0].action").value("SIGNING_KEY_REGENERATED"));
    }

    @Test
    void listAuditLogs_withoutFilters_returnsLatestFirst() throws Exception {
        POST("/api/merchants", merchantPayload("First"));
        POST("/api/merchants", merchantPayload("Second"));

        GET("/api/audit-logs?entityType=MERCHANT&action=CREATE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].description", containsString("Second")));
    }
}
