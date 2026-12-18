
package com.shopsphere.product.dto;

import java.time.Instant;

public record ProductReviewResponse(
        Long id,
        Long productId,
        String reviewerName,
        Integer rating,
        String comment,
        Instant createdAt
) {
}
