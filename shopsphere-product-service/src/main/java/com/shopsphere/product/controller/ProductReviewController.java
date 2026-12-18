
package com.shopsphere.product.controller;

import com.shopsphere.product.dto.ProductReviewRequest;
import com.shopsphere.product.dto.ProductReviewResponse;
import com.shopsphere.product.dto.ProductRatingResponse;

import com.shopsphere.product.service.ProductReviewService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products/{productId}")
@RequiredArgsConstructor
public class ProductReviewController {

    private final ProductReviewService reviewService;

    @PostMapping("/reviews")
    public ResponseEntity<ProductReviewResponse> createReview(
            @PathVariable Long productId,
            @Valid @RequestBody ProductReviewRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(productId, request));
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<ProductReviewResponse>> getReviews(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                reviewService.getReviews(productId)
        );
    }

    @GetMapping("/rating")
    public ResponseEntity<ProductRatingResponse> getProductRating(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                reviewService.getProductRating(productId)
        );
    }
}
