
package com.shopsphere.payment.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;

@Component
public class RazorpayWebhookVerifier {

    private final String webhookSecret;

    public RazorpayWebhookVerifier(
            @Value("${razorpay.webhook-secret:}") String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    public boolean verify(String rawBody, String receivedSignature) {

        if (webhookSecret == null || webhookSecret.isBlank()
                || rawBody == null || rawBody.isBlank()
                || receivedSignature == null
                || !receivedSignature.matches("[0-9a-fA-F]{64}")) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] digest = mac.doFinal(
                    rawBody.getBytes(StandardCharsets.UTF_8)
            );

            String generatedSignature = HexFormat.of().formatHex(digest);

            return MessageDigest.isEqual(
                    generatedSignature.getBytes(StandardCharsets.US_ASCII),
                    receivedSignature.toLowerCase()
                            .getBytes(StandardCharsets.US_ASCII)
            );

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Unable to verify Razorpay webhook signature",
                    exception
            );
        }
    }
}
