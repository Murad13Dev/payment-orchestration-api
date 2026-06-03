package com.payment.orchestration.payment.dto;

import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class CreatePaymentRequest {

    @NotBlank
    @Size(max = 255)
    private String merchantOrderId;

    @NotNull
    @Positive
    private Long amount;

    @NotBlank
    @Size(min = 3, max = 3)
    @Pattern(regexp = "[A-Z]{3}", message = "Currency must be a 3-letter ISO 4217 code in uppercase")
    private String currency;

    private PaymentType type;

    private PaymentMethod paymentMethod;

    private UUID checkoutOptionId;

    @Size(max = 500)
    private String description;

    @Size(max = 1000)
    private String returnUrl;

    @Size(max = 1000)
    private String webhookUrl;

    @Size(max = 100)
    private String routingGroup;

    @Valid
    private CustomerRequest customer;

    private Map<String, Object> metadata;

    @Getter
    @Setter
    public static class CustomerRequest {

        @Email
        @Size(max = 255)
        private String email;

        @Size(max = 50)
        private String phone;

        @Size(max = 45)
        private String ip;

        @Size(min = 2, max = 2)
        private String country;
    }
}
