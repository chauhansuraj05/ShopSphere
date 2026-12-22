package com.shopsphere.payment.service;

import com.shopsphere.payment.dto.PaymentRequest;
import com.shopsphere.payment.dto.PaymentResponse;
import com.shopsphere.payment.dto.PaymentVerificationRequest;

import java.util.List;

public interface PaymentService {

    PaymentResponse createPayment(PaymentRequest request);

    PaymentResponse getPayment(Long paymentId);

    List<PaymentResponse> getCustomerPayments(Long customerId);

    PaymentResponse verifyPayment(PaymentVerificationRequest request);
}
