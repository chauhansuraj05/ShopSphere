package com.shopsphere.payment.service;

import com.shopsphere.payment.client.OrderServiceClient;
import com.shopsphere.payment.client.OrderServiceClient.OrderDetails;

import com.shopsphere.payment.dto.PaymentRequest;
import com.shopsphere.payment.dto.PaymentResponse;

import com.shopsphere.payment.entity.Payment;

import com.shopsphere.payment.enums.PaymentMethod;
import com.shopsphere.payment.enums.PaymentStatus;

import com.shopsphere.payment.exception.PaymentNotFoundException;
import com.shopsphere.payment.exception.PaymentConflictException;

import com.shopsphere.payment.repository.PaymentRepository;
import com.shopsphere.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import com.shopsphere.payment.client.RazorpayOrderClient;
import com.shopsphere.payment.client.RazorpaySignatureVerifier;
import com.shopsphere.payment.dto.PaymentVerificationRequest;
import com.shopsphere.payment.exception.InvalidPaymentSignatureException;
import com.shopsphere.payment.dto.PaymentCheckoutResponse;
import org.springframework.beans.factory.annotation.Value;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderServiceClient orderServiceClient;
    private final RazorpayOrderClient razorpayOrderClient;
    private final RazorpaySignatureVerifier signatureVerifier;

    @Value("${razorpay.key-id}")
    private String razorpayKeyId;



    @Override
    public PaymentResponse createPayment(PaymentRequest request) {

        if (request.method() == PaymentMethod.UPI
                && request.paymentApp() == null) {
            throw new IllegalArgumentException(
                    "Select a UPI application"
            );
        }

        if (request.method() != PaymentMethod.UPI
                && request.paymentApp() != null) {
            throw new IllegalArgumentException(
                    "Payment app is only applicable for UPI"
            );
        }

        // Check whether this request was already processed.
        var existing = paymentRepository.findByIdempotencyKey(
                request.idempotencyKey()
        );

        if (existing.isPresent()) {
            Payment payment = existing.get();

            if (!payment.getOrderId().equals(request.orderId())
                    || payment.getMethod() != request.method()
                    || payment.getPaymentApp() != request.paymentApp()) {

                throw new PaymentConflictException(
                        "Idempotency key was already used"
                );
            }

            return toResponse(payment);
        }

        // Retrieve trusted order information.
        OrderDetails order = orderServiceClient.getOrder(
                request.orderId()
        );

        if (!"CONFIRMED".equals(order.status())) {
            throw new IllegalStateException(
                    "Only confirmed orders can be paid"
            );
        }

        // Create local payment record first.
        Payment payment = new Payment();

        payment.setOrderId(order.id());
        payment.setCustomerId(order.customerId());
        payment.setAmount(order.totalAmount());

        payment.setMethod(request.method());
        payment.setPaymentApp(request.paymentApp());

        payment.setStatus(PaymentStatus.PENDING);

        payment.setPaymentReference(
                "PAY-" + java.util.UUID.randomUUID()
        );

        payment.setIdempotencyKey(request.idempotencyKey());

        payment = paymentRepository.save(payment);

        try {
            // Create actual Razorpay gateway order.
            RazorpayOrderClient.RazorpayOrderResponse gatewayOrder =
                    razorpayOrderClient.createOrder(
                            payment.getAmount(),
                            payment.getPaymentReference(),
                            payment.getId(),
                            payment.getOrderId()
                    );

            payment.setRazorpayOrderId(gatewayOrder.id());

            Payment updatedPayment = paymentRepository.save(payment);

            return toResponse(updatedPayment);

        } catch (RuntimeException exception) {

            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            throw exception;
        }
    }


    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(
                        "Payment not found: " + paymentId
                ));

        return toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getCustomerPayments(Long customerId) {

        return paymentRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getCustomerId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getMethod(),
                payment.getPaymentApp(),
                payment.getPaymentReference(),
                payment.getRazorpayOrderId(),
                payment.getGatewayTransactionId(),
                payment.getCreatedAt()
        );
    }


    @Override
    public PaymentResponse verifyPayment(
            PaymentVerificationRequest request) {

        if (request.razorpayOrderId() == null
                || request.razorpayOrderId().isBlank()
                || request.razorpayPaymentId() == null
                || request.razorpayPaymentId().isBlank()
                || request.razorpaySignature() == null
                || request.razorpaySignature().isBlank()) {

            throw new IllegalArgumentException(
                    "All Razorpay verification fields are required");
        }

        // Find the payment created earlier by ShopSphere.
        Payment payment = paymentRepository
                .findByRazorpayOrderId(request.razorpayOrderId())
                .orElseThrow(() -> new PaymentNotFoundException(
                        "Payment not found for Razorpay Order ID"));


// Allow safe retries of the same successful callback.
        if (payment.getStatus() == PaymentStatus.SUCCESS) {

            if (request.razorpayPaymentId().equals(
                    payment.getGatewayTransactionId())) {

                // Retry the order update if an earlier notification failed.
                orderServiceClient.markOrderPaid(payment.getOrderId());

                return toResponse(payment);
            }

            throw new PaymentConflictException(
                    "Payment was already completed with another transaction");
        }


        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentConflictException(
                    "Only pending payments can be verified");
        }

        // Use the order ID saved in our database, not a
        // client-supplied value as the HMAC message's order ID.
        boolean valid = signatureVerifier.verify(
                payment.getRazorpayOrderId(),
                request.razorpayPaymentId(),
                request.razorpaySignature()
        );

        if (!valid) {
            throw new InvalidPaymentSignatureException(
                    "Razorpay payment signature is invalid");
        }

        // Signature is valid. Save the gateway payment ID.
        payment.setGatewayTransactionId(
                request.razorpayPaymentId());

        payment.setStatus(PaymentStatus.SUCCESS);

        Payment savedPayment = paymentRepository.save(payment);

// Notify Order Service after saving successful payment.
        orderServiceClient.markOrderPaid(savedPayment.getOrderId());

        return toResponse(savedPayment);

    }


    @Override
    public PaymentCheckoutResponse getCheckoutDetails(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found: " + paymentId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentConflictException(
                    "Only pending payments can open Checkout");
        }

        if (payment.getRazorpayOrderId() == null
                || payment.getRazorpayOrderId().isBlank()) {
            throw new PaymentConflictException(
                    "Razorpay Order ID is missing");
        }

        long amountInPaise = payment.getAmount()
                .movePointRight(2)
                .longValueExact();

        return new PaymentCheckoutResponse(
                payment.getId(),
                razorpayKeyId,
                payment.getRazorpayOrderId(),
                amountInPaise,
                "INR",
                "ShopSphere",
                "Payment for ShopSphere order " + payment.getOrderId()
        );
    }


}
