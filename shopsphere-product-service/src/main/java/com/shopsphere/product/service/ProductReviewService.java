
package com.shopsphere.product.service;

import com.shopsphere.product.dto.ProductReviewRequest;
import com.shopsphere.product.dto.ProductReviewResponse;
import com.shopsphere.product.dto.ProductRatingResponse;

import java.util.List;

public interface ProductReviewService {

    ProductReviewResponse createReview(
            Long productId,
            ProductReviewRequest request
    );

    List<ProductReviewResponse> getReviews(Long productId);

    ProductRatingResponse getProductRating(Long productId);
}
