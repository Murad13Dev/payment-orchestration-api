package com.payment.orchestration.checkout.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class ProcessCheckoutRequest {

    @NotNull
    private UUID checkoutOptionId;

    @Valid
    private CustomerInfo customer;

    private Map<String, String> additionalFields;

    @Getter
    @Setter
    public static class CustomerInfo {

        @Email
        @Size(max = 255)
        private String email;

        @Size(max = 50)
        private String phone;

        @Size(min = 2, max = 2)
        private String country;
    }
}
