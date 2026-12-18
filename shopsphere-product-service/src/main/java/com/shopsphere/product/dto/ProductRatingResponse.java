
package com.shopsphere.product.dto;

public record ProductRatingResponse(
        Long productId,
        Double averageRating,
        Long totalReviews
) {
}
