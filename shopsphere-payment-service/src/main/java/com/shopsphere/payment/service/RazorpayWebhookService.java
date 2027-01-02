package com.shopsphere.payment.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import com.shopsphere.payment.client.RazorpayWebhookVerifier;
import com.shopsphere.payment.entity.Payment;
import com.shopsphere.payment.enums.PaymentStatus;
import com.shopsphere.payment.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class RazorpayWebhookService {

    private final RazorpayWebhookVerifier webhookVerifier;
    private final PaymentRepository paymentRepository;
    private final JsonMapper jsonMapper;

    @Transactional
    public void handleWebhook(String rawBody, String signature) {

        if (!webhookVerifier.verify(rawBody, signature)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid Razorpay webhook signature"
            );
        }

        final JsonNode root;

        try {
            root = jsonMapper.readTree(rawBody);
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid webhook JSON"
            );
        }

        String event = root.path("event").asText("");

        if (!"payment.failed".equals(event)) {
            log.info("Ignoring unsupported Razorpay event: {}", event);
            return;
        }

        JsonNode paymentEntity = root
                .path("payload")
                .path("payment")
                .path("entity");

        String razorpayOrderId =
                paymentEntity.path("order_id").asText("");

        String razorpayPaymentId =
                paymentEntity.path("id").asText("");

        if (razorpayOrderId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Razorpay order ID is missing"
            );
        }

        Payment payment = paymentRepository
                .findByRazorpayOrderId(razorpayOrderId)
                .orElse(null);

        if (payment == null) {
            log.warn("Received payment.failed for an unknown Razorpay order");
            return;
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            log.warn(
                    "Ignoring failure event for successful payment ID: {}",
                    payment.getId()
            );
            return;
        }

        if (payment.getStatus() == PaymentStatus.FAILED) {
            log.info("Payment {} is already marked FAILED", payment.getId());
            return;
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            log.warn(
                    "Ignoring failure event for payment {} with status {}",
                    payment.getId(),
                    payment.getStatus()
            );
            return;
        }

        payment.setStatus(PaymentStatus.FAILED);

        if (!razorpayPaymentId.isBlank()) {
            payment.setGatewayTransactionId(razorpayPaymentId);
        }

        paymentRepository.save(payment);

        log.info(
                "Payment {} marked FAILED after verified Razorpay webhook",
                payment.getId()
        );
    }
}
