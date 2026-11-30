package com.localmarket.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateStoreRequest(
        @NotBlank(message = "Store name is required")
        @Size(max = 120, message = "Store name must be at most 120 characters") String name,
        @Size(max = 1000, message = "Description must be at most 1000 characters") String description,
        @Size(max = 255, message = "Address must be at most 255 characters") String addressText,
        @NotNull(message = "Latitude is required")
        @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @NotNull(message = "Longitude is required")
        @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
        @NotNull(message = "Category is required") Long categoryId,
        @Size(max = 120, message = "Pickup hours must be at most 120 characters") String pickupHours,
        @DecimalMin("0.5") @DecimalMax("50.0") Double deliveryRadiusKm) {
}