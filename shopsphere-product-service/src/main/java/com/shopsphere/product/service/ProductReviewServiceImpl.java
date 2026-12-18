package com.shopsphere.product.service;

import com.shopsphere.product.dto.ProductReviewRequest;
import com.shopsphere.product.dto.ProductReviewResponse;
import com.shopsphere.product.dto.ProductRatingResponse;

import com.shopsphere.product.entity.Product;
import com.shopsphere.product.entity.ProductReview;

import com.shopsphere.product.exception.ProductNotFoundException;

import com.shopsphere.product.repository.ProductRepository;
import com.shopsphere.product.repository.ProductReviewRepository;

import com.shopsphere.product.service.ProductReviewService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductReviewServiceImpl
        implements ProductReviewService {

    private final ProductRepository productRepository;
    private final ProductReviewRepository reviewRepository;

    @Override
    @Transactional
    public ProductReviewResponse createReview(
            Long productId,
            ProductReviewRequest request) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product not found with id: " + productId
                ));

        ProductReview review = new ProductReview();

        review.setProduct(product);
        review.setReviewerName(request.reviewerName());
        review.setRating(request.rating());
        review.setComment(request.comment());

        ProductReview savedReview = reviewRepository.save(review);

        return toResponse(savedReview);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductReviewResponse> getReviews(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(
                    "Product not found with id: " + productId
            );
        }

        return reviewRepository
                .findByProduct_IdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductRatingResponse getProductRating(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(
                    "Product not found with id: " + productId
            );
        }

        Double averageRating =
                reviewRepository.findAverageRatingByProductId(productId);

        Long totalReviews =
                reviewRepository.countByProduct_Id(productId);

        return new ProductRatingResponse(
                productId,
                averageRating == null ? 0.0 : averageRating,
                totalReviews
        );
    }

    private ProductReviewResponse toResponse(ProductReview review) {

        return new ProductReviewResponse(
                review.getId(),
                review.getProduct().getId(),
                review.getReviewerName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
