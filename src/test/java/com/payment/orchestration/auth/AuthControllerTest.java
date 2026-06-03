package com.payment.orchestration.auth;

import com.payment.orchestration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest extends BaseIntegrationTest {

    @Test
    void login_withValidCredentials_returnsTokens() throws Exception {
        POST_NOAUTH("/api/auth/login", Map.of("email", "admin@payment.com", "password", "Admin@123456!"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.requiresTwoFa").value(false))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.expiresIn").value(900));
    }

    @Test
    void login_withWrongPassword_returnsUnauthorized() throws Exception {
        POST_NOAUTH("/api/auth/login", Map.of("email", "admin@payment.com", "password", "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("AUTH_001"));
    }

    @Test
    void login_withUnknownEmail_returnsUnauthorized() throws Exception {
        POST_NOAUTH("/api/auth/login", Map.of("email", "nobody@payment.com", "password", "pass"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("AUTH_001"));
    }

    @Test
    void login_withMissingFields_returnsBadRequest() throws Exception {
        POST_NOAUTH("/api/auth/login", Map.of("email", "not-an-email"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void refresh_withValidToken_returnsNewTokens() throws Exception {
        MvcResult login = POST_NOAUTH("/api/auth/login",
                Map.of("email", "admin@payment.com", "password", "Admin@123456!"))
                .andReturn();

        String body = login.getResponse().getContentAsString();
        String refreshToken = objectMapper.readTree(body).path("data").path("refreshToken").asText();

        POST_NOAUTH("/api/auth/refresh", Map.of("refreshToken", refreshToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty());
    }

    @Test
    void refresh_withInvalidToken_returnsUnauthorized() throws Exception {
        POST_NOAUTH("/api/auth/refresh", Map.of("refreshToken", "invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("AUTH_004"));
    }

    @Test
    void protectedEndpoint_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/api/merchants")
                .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_withValidToken_succeeds() throws Exception {
        GET("/api/merchants")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
