package com.payment.orchestration.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Auth
    INVALID_CREDENTIALS("AUTH_001", "Invalid email or password", HttpStatus.UNAUTHORIZED),
    INVALID_2FA_CODE("AUTH_002", "Invalid or expired 2FA code", HttpStatus.UNPROCESSABLE_ENTITY),
    TOKEN_EXPIRED("AUTH_003", "Token has expired", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID("AUTH_004", "Token is invalid", HttpStatus.UNAUTHORIZED),
    ACCESS_DENIED("AUTH_005", "Access denied", HttpStatus.FORBIDDEN),
    USER_DISABLED("AUTH_006", "User account is disabled", HttpStatus.FORBIDDEN),
    TWO_FA_NOT_CONFIGURED("AUTH_007", "2FA is not configured for this account", HttpStatus.BAD_REQUEST),

    // Common
    RESOURCE_NOT_FOUND("COMMON_001", "Resource not found", HttpStatus.NOT_FOUND),
    DUPLICATE_ENTRY("COMMON_002", "Resource already exists", HttpStatus.CONFLICT),
    VALIDATION_ERROR("COMMON_003", "Validation failed", HttpStatus.BAD_REQUEST),
    INVALID_STATUS_TRANSITION("COMMON_004", "Invalid status transition", HttpStatus.BAD_REQUEST),

    // Business Entity
    BUSINESS_ENTITY_NOT_FOUND("BE_001", "Business entity not found", HttpStatus.NOT_FOUND),

    // Merchant
    MERCHANT_NOT_FOUND("MERCHANT_001", "Merchant not found", HttpStatus.NOT_FOUND),

    // Provider
    PROVIDER_NOT_FOUND("PROVIDER_001", "Provider not found", HttpStatus.NOT_FOUND),
    PROVIDER_ADAPTER_NOT_FOUND("PROVIDER_002", "No adapter registered for this provider", HttpStatus.INTERNAL_SERVER_ERROR),

    // Terminal
    TERMINAL_NOT_FOUND("TERMINAL_001", "Terminal not found", HttpStatus.NOT_FOUND),
    TERMINAL_CREDENTIALS_NOT_FOUND("TERMINAL_002", "No active credentials found for terminal", HttpStatus.NOT_FOUND),

    // Shop
    SHOP_NOT_FOUND("SHOP_001", "Shop not found", HttpStatus.NOT_FOUND),
    SIGNING_KEY_GENERATION_FAILED("SHOP_002", "Failed to generate signing key", HttpStatus.INTERNAL_SERVER_ERROR),

    // Connector
    CONNECTOR_NOT_FOUND("CONNECTOR_001", "Connector not found", HttpStatus.NOT_FOUND),

    // Checkout Option
    CHECKOUT_OPTION_NOT_FOUND("CHECKOUT_001", "Checkout option not found", HttpStatus.NOT_FOUND),

    // API Key
    API_KEY_NOT_FOUND("APIKEY_001", "API key not found", HttpStatus.NOT_FOUND),

    // Merchant API Authentication
    MERCHANT_API_KEY_INVALID("MAUTH_001", "Invalid or missing API key", HttpStatus.UNAUTHORIZED),
    MERCHANT_API_KEY_DISABLED("MAUTH_002", "API key is disabled", HttpStatus.UNAUTHORIZED),
    MERCHANT_SHOP_INACTIVE("MAUTH_003", "Shop is not active", HttpStatus.FORBIDDEN),
    MERCHANT_SIGNATURE_INVALID("MAUTH_004", "Request signature is invalid", HttpStatus.UNAUTHORIZED),
    MERCHANT_TIMESTAMP_EXPIRED("MAUTH_005", "Request timestamp is expired or out of range", HttpStatus.UNAUTHORIZED),
    MERCHANT_REPLAY_DETECTED("MAUTH_006", "Duplicate request detected", HttpStatus.CONFLICT),

    // Risk
    RISK_BLOCKED("RISK_001", "Payment blocked by risk policy", HttpStatus.FORBIDDEN),

    // Admin User Management
    ADMIN_USER_NOT_FOUND("ADMIN_001", "Admin user not found", HttpStatus.NOT_FOUND),
    CANNOT_DISABLE_LAST_SUPER_ADMIN("ADMIN_002", "Cannot disable the last active Super Admin", HttpStatus.CONFLICT),
    CANNOT_MODIFY_SELF("ADMIN_003", "Cannot modify your own account through this endpoint", HttpStatus.BAD_REQUEST),
    ADMIN_EMAIL_ALREADY_EXISTS("ADMIN_004", "An admin with this email already exists", HttpStatus.CONFLICT),

    // Payment
    PAYMENT_NOT_FOUND("PAY_001", "Payment not found", HttpStatus.NOT_FOUND),
    PAYMENT_DUPLICATE_ORDER("PAY_002", "A payment with this merchant order ID already exists", HttpStatus.CONFLICT),
    PAYMENT_INVALID_TRANSITION("PAY_003", "Invalid payment status transition", HttpStatus.UNPROCESSABLE_ENTITY),
    PAYMENT_TERMINAL_STATE("PAY_004", "Payment is in a terminal state and cannot be modified", HttpStatus.UNPROCESSABLE_ENTITY),
    NO_CONNECTOR_AVAILABLE("PAY_005", "No available connector matched the payment criteria", HttpStatus.UNPROCESSABLE_ENTITY);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
