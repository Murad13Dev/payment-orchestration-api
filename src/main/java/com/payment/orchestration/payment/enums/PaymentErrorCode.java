package com.payment.orchestration.payment.enums;

/**
 * Normalized internal payment error codes.
 *
 * Every provider adapter maps its raw errors to one of these codes.
 * retryable=true  → cascade may try the next connector
 * retryable=false → hard stop; no further connectors attempted
 *
 * customerMessage() returns a safe, non-technical string suitable for the checkout UI.
 * It deliberately hides provider internals (security + UX).
 */
public enum PaymentErrorCode {

    INSUFFICIENT_FUNDS(false,
            "Payment was declined. Please check your account balance."),

    CARD_DECLINED(false,
            "Payment was declined. Please try a different payment method."),

    INVALID_CARD(false,
            "The provided payment details are invalid. Please check and try again."),

    FRAUD_SUSPECTED(false,
            "Payment was declined."),

    LIMIT_EXCEEDED(false,
            "Payment amount exceeds the allowed limit for this method."),

    INVALID_CUSTOMER_DATA(false,
            "The provided customer details are invalid."),

    PROVIDER_TIMEOUT(true,
            "Payment processing timed out. Please try again."),

    PROVIDER_UNAVAILABLE(true,
            "Payment service is temporarily unavailable. Please try again shortly."),

    PROVIDER_REJECTED(false,
            "Payment was declined by the payment provider."),

    UNKNOWN_PROVIDER_ERROR(true,
            "An error occurred during payment processing. Please try again.");

    private final boolean retryable;
    private final String  customerMessage;

    PaymentErrorCode(boolean retryable, String customerMessage) {
        this.retryable       = retryable;
        this.customerMessage = customerMessage;
    }

    public boolean isRetryable()      { return retryable; }
    public String  customerMessage()  { return customerMessage; }
}
