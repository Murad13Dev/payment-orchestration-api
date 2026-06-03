package com.payment.orchestration.auth.security;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class AdminPrincipal {
    private final UUID   id;
    private final String email;
    private final String role;
}
