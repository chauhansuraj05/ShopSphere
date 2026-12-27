
package com.shopsphere.payment.client;

import com.shopsphere.payment.exception.OrderNotFoundException;
import com.shopsphere.payment.exception.OrderServiceException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;

@Component
public class OrderServiceClient {

    private final RestClient restClient;
    private final String internalServiceSecret;

    public OrderServiceClient(
            RestClient.Builder builder,
            @Value("${order.service.url}") String orderServiceUrl,
            @Value("${internal.service.secret}") String internalServiceSecret) {

        this.restClient = builder
                .baseUrl(orderServiceUrl)
                .build();

        this.internalServiceSecret = internalServiceSecret;
    }

    public OrderDetails getOrder(Long orderId) {

        try {
            return restClient.get()
                    .uri("/orders/{id}", orderId)
                    .retrieve()
                    .body(OrderDetails.class);

        } catch (RestClientResponseException exception) {

            if (exception.getStatusCode().value() == 404) {
                throw new OrderNotFoundException(
                        "Order not found: " + orderId);
            }

            throw new OrderServiceException(
                    "Unable to retrieve order details");

        } catch (RestClientException exception) {

            throw new OrderServiceException(
                    "Order Service is unavailable");
        }
    }

    // Notify Order Service after successful payment verification.
    public void markOrderPaid(Long orderId) {

        try {
            restClient.patch()
                    .uri("/orders/{id}/payment-success", orderId)
                    .header(
                            "X-Internal-Service-Secret",
                            internalServiceSecret)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException exception) {

            throw new OrderServiceException(
                    "Unable to update order payment status");
        }
    }

    public record OrderDetails(
            Long id,
            Long customerId,
            String status,
            BigDecimal totalAmount
    ) {
    }
}
