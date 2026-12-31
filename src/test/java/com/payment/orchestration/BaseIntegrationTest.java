package com.payment.orchestration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.orchestration.admin.repository.AdminUserRepository;
import com.payment.orchestration.auth.security.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    // ── Shared containers ─────────────────────────────────────────────────────
    // Started once per JVM and never stopped by JUnit: Spring caches the context across
    // test classes, so the containers must outlive each class. Ryuk removes them at exit.
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @SuppressWarnings("resource")
    static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    static {
        POSTGRES.start();
        REDIS.start();
    }

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
    }

    @Autowired protected MockMvc        mockMvc;
    @Autowired protected ObjectMapper   objectMapper;
    @Autowired protected JwtService     jwtService;
    @Autowired protected AdminUserRepository adminUserRepository;
    @Autowired protected JdbcTemplate   jdbc;

    protected String jwtToken;

    @BeforeEach
    void setUpJwt() {
        var admin = adminUserRepository.findByEmail("admin@payment.com")
                .orElseThrow(() -> new IllegalStateException("Super admin not seeded"));
        jwtToken = jwtService.generateAccessToken(admin);
    }

    @AfterEach
    void cleanDatabase() {
        jdbc.execute("DELETE FROM audit_logs");
        jdbc.execute("DELETE FROM shop_api_keys");
        jdbc.execute("DELETE FROM checkout_option_additional_fields");
        jdbc.execute("DELETE FROM checkout_options");
        jdbc.execute("DELETE FROM connector_filters");
        jdbc.execute("DELETE FROM shop_connectors");
        jdbc.execute("DELETE FROM shop_checkout_settings");
        jdbc.execute("DELETE FROM shop_processing_settings");
        jdbc.execute("DELETE FROM shops");
        jdbc.execute("DELETE FROM psp_terminals");
        jdbc.execute("DELETE FROM merchants");
        jdbc.execute("DELETE FROM providers");
        jdbc.execute("DELETE FROM business_entities");
    }

    // ── MockMvc helpers ───────────────────────────────────────────────────────

    protected ResultActions GET(String url) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.get(url)
                .header("Authorization", "Bearer " + jwtToken)
                .accept(MediaType.APPLICATION_JSON));
    }

    protected ResultActions POST(String url, Object body) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(url)
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .accept(MediaType.APPLICATION_JSON));
    }

    protected ResultActions POST_NOAUTH(String url, Object body) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .accept(MediaType.APPLICATION_JSON));
    }

    protected ResultActions PATCH(String url, Object body) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.patch(url)
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .accept(MediaType.APPLICATION_JSON));
    }

    protected ResultActions PUT(String url, Object body) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.put(url)
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))
                .accept(MediaType.APPLICATION_JSON));
    }

    // ── Request body helpers ──────────────────────────────────────────────────

    protected java.util.Map<String, Object> merchantPayload(String name) {
        return java.util.Map.of(
                "name", name, "country", "US",
                "registrationFlow", "CORPORATE", "registryName", name + " Ltd",
                "contactEmail", name.toLowerCase().replace(" ", "") + "@test.com"
        );
    }

    protected java.util.Map<String, Object> providerPayload(String name) {
        return java.util.Map.of(
                "name", name, "country", "US",
                "registrationFlow", "CORPORATE", "registryName", name + " Ltd",
                "contactEmail", name.toLowerCase().replace(" ", "") + "@test.com"
        );
    }
}
