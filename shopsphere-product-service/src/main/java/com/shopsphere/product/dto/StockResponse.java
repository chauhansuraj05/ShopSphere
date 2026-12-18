
package com.shopsphere.product.dto;

public record StockResponse(
        Long productId,
        String productName,
        Integer availableStock
) {
}
