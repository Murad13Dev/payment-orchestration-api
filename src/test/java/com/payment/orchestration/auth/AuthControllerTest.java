package com.payment.orchestration.auth;

import com.payment.orchestration.BaseIntegrationTest;
import com.payment.orchestration.admin.entity.AdminUser;
import dev.samstevens.totp.code.CodeGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest extends BaseIntegrationTest {

    @Autowired private CodeGenerator codeGenerator;

    private void setTotp(String secret, boolean enabled) {
        AdminUser admin = adminUserRepository.findByEmail("admin@payment.com").orElseThrow();
        admin.setTotpSecret(secret);
        admin.setTotpEnabled(enabled);
        adminUserRepository.save(admin);
    }

    @Test
    void login_withValidCredentials_returnsAccessToken() throws Exception {
        POST_NOAUTH("/admin/auth/login", Map.of("email", "admin@payment.com", "password", "Admin@123456!"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.requiresTwoFa").value(false))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").doesNotExist())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.expiresIn").value(3600));
    }

    @Test
    void login_withWrongPassword_returnsUnauthorized() throws Exception {
        POST_NOAUTH("/admin/auth/login", Map.of("email", "admin@payment.com", "password", "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("AUTH_001"));
    }

    @Test
    void login_withUnknownEmail_returnsUnauthorized() throws Exception {
        POST_NOAUTH("/admin/auth/login", Map.of("email", "nobody@payment.com", "password", "pass"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("AUTH_001"));
    }

    @Test
    void login_withMissingFields_returnsBadRequest() throws Exception {
        POST_NOAUTH("/admin/auth/login", Map.of("email", "not-an-email"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void login_withTwoFaEnabled_issuesAccessTokenOnlyAfterValidCode() throws Exception {
        String secret = "JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP";
        setTotp(secret, true);
        try {
            MvcResult login = POST_NOAUTH("/admin/auth/login",
                    Map.of("email", "admin@payment.com", "password", "Admin@123456!"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.requiresTwoFa").value(true))
                    .andExpect(jsonPath("$.data.accessToken").doesNotExist())
                    .andReturn();
            String tempToken = objectMapper.readTree(login.getResponse().getContentAsString())
                    .path("data").path("tempToken").asText();

            String code = codeGenerator.generate(secret, System.currentTimeMillis() / 1000 / 30);
            POST_NOAUTH("/admin/auth/2fa/verify", Map.of("tempToken", tempToken, "otpCode", code))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.accessToken").isNotEmpty());

            // A code from an hour ago is outside the accepted time window
            String oldCode = codeGenerator.generate(secret, System.currentTimeMillis() / 1000 / 30 - 120);
            POST_NOAUTH("/admin/auth/2fa/verify", Map.of("tempToken", tempToken, "otpCode", oldCode))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.errorCode").value("AUTH_002"));
        } finally {
            setTotp(null, false);
        }
    }

    @Test
    void verifyTwoFa_withInvalidTempToken_returnsUnauthorized() throws Exception {
        POST_NOAUTH("/admin/auth/2fa/verify", Map.of("tempToken", "invalid-token", "otpCode", "123456"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("AUTH_004"));
    }

    @Test
    void protectedEndpoint_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .get("/admin/merchants")
                .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_withValidToken_succeeds() throws Exception {
        GET("/admin/merchants")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
