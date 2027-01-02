package com.shopsphere.payment.controller;

import com.shopsphere.payment.service.RazorpayWebhookService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
public class RazorpayWebhookController {

    private final RazorpayWebhookService webhookService;

    @PostMapping(
            value = "/webhook",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Void> handleWebhook(
            @RequestBody String rawBody,
            @RequestHeader(
                    value = "X-Razorpay-Signature",
                    required = false
            ) String signature
    ) {

        webhookService.handleWebhook(rawBody, signature);

        return ResponseEntity.status(HttpStatus.OK).build();
    }
}