package com.localmarket.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotNull(message = "Listing is required") Long listingId,
        @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 50, message = "Quantity must be at most 50") int quantity) {
}