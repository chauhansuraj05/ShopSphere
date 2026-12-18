
package com.shopsphere.order.client;

import com.shopsphere.order.exception.InsufficientStockException;
import com.shopsphere.order.exception.ProductServiceException;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Component;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.time.Instant;

@Component
public class ProductServiceClient {

    private final RestClient restClient;

    public ProductServiceClient(
            RestClient.Builder builder,
            @Value("${product.service.url}") String productServiceUrl) {

        this.restClient = builder
                .baseUrl(productServiceUrl)
                .build();
    }

    public ProductDetails getProduct(Long productId) {
        try {
            return restClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .body(ProductDetails.class);

        } catch (RestClientResponseException exception) {
            throw new ProductServiceException(
                    "Unable to retrieve product: " + productId,
                    exception
            );

        } catch (RestClientException exception) {
            throw new ProductServiceException(
                    "Product Service is unavailable",
                    exception
            );
        }
    }

    public void reduceStock(Long productId, Integer quantity) {
        updateStock(
                "/products/{id}/stock/reduce",
                productId,
                quantity
        );
    }

    public void addStock(Long productId, Integer quantity) {
        updateStock(
                "/products/{id}/stock/add",
                productId,
                quantity
        );
    }

    private void updateStock(
            String endpoint,
            Long productId,
            Integer quantity) {

        try {
            restClient.patch()
                    .uri(endpoint, productId)
                    .body(new StockChangeRequest(quantity))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException exception) {

            if (exception.getStatusCode().value() == 409) {
                throw new InsufficientStockException(
                        "Insufficient stock for product ID: " + productId
                );
            }

            throw new ProductServiceException(
                    "Unable to update stock for product: " + productId,
                    exception
            );

        } catch (RestClientException exception) {
            throw new ProductServiceException(
                    "Product Service is unavailable",
                    exception
            );
        }
    }

    public record ProductDetails(
            Long id,
            String name,
            String description,
            BigDecimal price,
            Integer stockQuantity,
            String category,
            String imageUrl,
            String status,
            Instant createdAt
    ) {
    }

    private record StockChangeRequest(Integer quantity) {
    }
}
