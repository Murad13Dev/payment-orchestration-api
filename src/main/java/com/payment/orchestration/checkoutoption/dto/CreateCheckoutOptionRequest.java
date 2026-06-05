package com.payment.orchestration.checkoutoption.dto;

import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreateCheckoutOptionRequest {

    @NotNull(message = "Shop ID is required")
    private UUID shopId;

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @Size(max = 255)
    private String customName;

    private CheckoutOptionStatus status = CheckoutOptionStatus.ENABLED;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @NotNull(message = "Payment type is required")
    private PaymentType paymentType;

    @Size(max = 3)
    private String currency;

    @DecimalMin("0.00") private BigDecimal minAmount;
    @DecimalMin("0.00") private BigDecimal maxAmount;
    @DecimalMin("0.00") private BigDecimal predefinedAmount1;
    @DecimalMin("0.00") private BigDecimal predefinedAmount2;
    @DecimalMin("0.00") private BigDecimal predefinedAmount3;
    @DecimalMin("0.00") private BigDecimal defaultAmount;

    @Size(min = 2, max = 2)
    private String customerCountry;

    @Size(max = 100)
    private String routingGroup;

    @Size(max = 500)
    private String footerText;

    @Size(max = 500)
    private String iconUrl;

    private boolean exitIframe;

    @Min(0) private int sortOrder;

    private UUID connectorId;
}
