package com.shopsphere.product.dto;

import jakarta.validation.constraints.*;

public record ProductReviewRequest(

        @NotBlank(message = "Reviewer name is required")
        @Size(max = 100)
        String reviewerName,

        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Minimum rating is 1")
        @Max(value = 5, message = "Maximum rating is 5")
        Integer rating,

        @NotBlank(message = "Review comment is required")
        @Size(max = 1000)
        String comment

) {
}
