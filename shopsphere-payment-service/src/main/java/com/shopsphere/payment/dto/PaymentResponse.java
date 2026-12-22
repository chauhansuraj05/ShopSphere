
package com.shopsphere.payment.dto;

import com.shopsphere.payment.enums.PaymentStatus;
import com.shopsphere.payment.enums.PaymentMethod;
import com.shopsphere.payment.enums.PaymentApp;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long orderId,
        Long customerId,
        BigDecimal amount,
        PaymentStatus status,
        PaymentMethod method,
        PaymentApp paymentApp,
        String paymentReference,
        String razorpayOrderId,
        String gatewayTransactionId,
        Instant createdAt
) {
}
