package com.payment.orchestration.auth.controller;

import com.payment.orchestration.auth.dto.AuthResponse;
import com.payment.orchestration.auth.dto.LoginRequest;
import com.payment.orchestration.auth.dto.VerifyTwoFaRequest;
import com.payment.orchestration.auth.service.AuthService;
import com.payment.orchestration.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(request)));
    }

    @PostMapping("/2fa/verify")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyTwoFa(@Valid @RequestBody VerifyTwoFaRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.verifyTwoFa(request)));
    }
}
