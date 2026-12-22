
package com.shopsphere.payment.client;

import com.shopsphere.payment.exception.PaymentGatewayException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class RazorpayOrderClient {

    private final RestClient restClient;

    public RazorpayOrderClient(
            RestClient.Builder builder,
            @Value("${razorpay.base-url}") String baseUrl,
            @Value("${razorpay.key-id}") String keyId,
            @Value("${razorpay.key-secret}") String keySecret) {

        this.restClient = builder
                .baseUrl(baseUrl)
                .defaultHeaders(headers ->
                        headers.setBasicAuth(keyId, keySecret))
                .build();
    }

    public RazorpayOrderResponse createOrder(
            BigDecimal amount,
            String receipt,
            Long paymentId,
            Long orderId) {

        long amountInPaise;

        try {
            amountInPaise = amount
                    .movePointRight(2)
                    .longValueExact();

        } catch (ArithmeticException exception) {
            throw new PaymentGatewayException(
                    "Invalid payment amount",
                    exception
            );
        }

        if (amountInPaise <= 0) {
            throw new PaymentGatewayException(
                    "Payment amount must be positive"
            );
        }

        RazorpayOrderRequest request = new RazorpayOrderRequest(
                amountInPaise,
                "INR",
                receipt,
                Map.of(
                        "payment_id", paymentId.toString(),
                        "shop_order_id", orderId.toString()
                )
        );

        try {
            RazorpayOrderResponse response = restClient.post()
                    .uri("/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(RazorpayOrderResponse.class);

            if (response == null || response.id() == null
                    || response.id().isBlank()) {
                throw new PaymentGatewayException(
                        "Razorpay returned an invalid order response"
                );
            }

            return response;

        } catch (RestClientResponseException exception) {
            throw new PaymentGatewayException(
                    "Razorpay rejected order creation. HTTP status: "
                            + exception.getStatusCode().value(),
                    exception
            );

        } catch (RestClientException exception) {
            throw new PaymentGatewayException(
                    "Unable to communicate with Razorpay",
                    exception
            );
        }
    }

    private record RazorpayOrderRequest(
            long amount,
            String currency,
            String receipt,
            Map<String, String> notes
    ) {
    }

    public record RazorpayOrderResponse(
            String id,
            String entity,
            long amount,
            String currency,
            String status,
            String receipt
    ) {
    }
}
