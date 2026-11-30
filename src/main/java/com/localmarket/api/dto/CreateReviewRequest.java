package com.localmarket.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateReviewRequest(
        @Min(value = 1, message = "Rating must be 1 to 5")
        @Max(value = 5, message = "Rating must be 1 to 5") int rating,
        @Size(max = 6, message = "Choose at most 6 tags") List<@Size(max = 40) String> tags,
        @Size(max = 1000, message = "Comment must be at most 1000 characters") String comment) {
}