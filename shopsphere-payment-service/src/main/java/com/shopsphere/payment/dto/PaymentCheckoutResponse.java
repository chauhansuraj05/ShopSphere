
package com.shopsphere.payment.dto;

public record PaymentCheckoutResponse(
        Long paymentId,
        String razorpayKeyId,
        String razorpayOrderId,
        long amount,
        String currency,
        String name,
        String description
) {
}
