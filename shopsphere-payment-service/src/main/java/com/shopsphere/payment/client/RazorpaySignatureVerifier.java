
package com.shopsphere.payment.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;

@Component
public class RazorpaySignatureVerifier {

    private final String keySecret;

    public RazorpaySignatureVerifier(
            @Value("${razorpay.key-secret}") String keySecret) {
        this.keySecret = keySecret;
    }

    public boolean verify(
            String storedOrderId,
            String paymentId,
            String receivedSignature) {

        if (storedOrderId == null || storedOrderId.isBlank()
                || paymentId == null || paymentId.isBlank()
                || receivedSignature == null
                || !receivedSignature.matches("[0-9a-fA-F]{64}")) {
            return false;
        }

        try {
            String message = storedOrderId + "|" + paymentId;

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    keySecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] digest = mac.doFinal(
                    message.getBytes(StandardCharsets.UTF_8)
            );

            String generatedSignature =
                    HexFormat.of().formatHex(digest);

            return MessageDigest.isEqual(
                    generatedSignature.getBytes(StandardCharsets.US_ASCII),
                    receivedSignature.toLowerCase(Locale.ROOT)
                            .getBytes(StandardCharsets.US_ASCII)
            );

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Unable to verify Razorpay signature",
                    exception
            );
        }
    }
}
