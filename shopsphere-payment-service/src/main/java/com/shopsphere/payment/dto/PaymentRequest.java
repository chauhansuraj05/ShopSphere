
package com.shopsphere.payment.dto;

import com.shopsphere.payment.enums.PaymentMethod;
import com.shopsphere.payment.enums.PaymentApp;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PaymentRequest(

        @NotNull(message = "Order ID is required")
        Long orderId,

        @NotNull(message = "Payment method is required")
        PaymentMethod method,

        PaymentApp paymentApp,

        @NotBlank(message = "Idempotency key is required")
        @Size(max = 100)
        String idempotencyKey

) {
}
