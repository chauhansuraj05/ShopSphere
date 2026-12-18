package com.shopsphere.product.dto;

import com.shopsphere.product.enums.ProductStatus;
import jakarta.validation.constraints.NotNull;


public record ProductStatusRequest(
        @NotNull(message = "Product status is required")
        ProductStatus status
) {
}