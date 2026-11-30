package com.localmarket.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record StoreDetail(
        Long id,
        String name,
        String description,
        String addressText,
        double latitude,
        double longitude,
        String categoryName,
        String pickupHours,
        BigDecimal deliveryRadiusKm,
        boolean open,
        boolean verified,
        BigDecimal ratingAvg,
        int reviewCount,
        List<ListingSummary> listings) {
}