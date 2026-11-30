package com.localmarket.api.dto;

import com.localmarket.api.domain.ListingType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ListingRequest(
        @NotNull(message = "Choose product or service") ListingType type,
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must be at most 150 characters") String title,
        @Size(max = 2000, message = "Description must be at most 2000 characters") String description,
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be more than zero")
        @Digits(integer = 8, fraction = 2, message = "Price can have at most 2 decimals") BigDecimal price,
        @Size(max = 20, message = "Condition must be at most 20 characters") String itemCondition,
        @Min(value = 0, message = "Quantity can't be negative") Integer quantity,
        @Size(max = 60, message = "Badge must be at most 60 characters") String badge,
        Long categoryId) {
}