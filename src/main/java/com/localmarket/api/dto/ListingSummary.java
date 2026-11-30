package com.localmarket.api.dto;

import com.localmarket.api.domain.Listing;
import com.localmarket.api.domain.ListingType;
import com.localmarket.api.domain.Store;
import java.math.BigDecimal;

public record ListingSummary(
        Long id,
        String title,
        BigDecimal price,
        ListingType type,
        String badge,
        String categoryName,
        Long storeId,
        String storeName,
        BigDecimal storeRating,
        int storeReviewCount,
        boolean storeVerified,
        Double distanceKm,
        double latitude,
        double longitude,
        boolean available,
        Integer quantity) {

    public static ListingSummary from(Listing l, Double distanceKm) {
        Store s = l.getStore();
        return new ListingSummary(l.getId(), l.getTitle(), l.getPrice(), l.getType(), l.getBadge(),
                l.getCategory().getName(), s.getId(), s.getName(), s.getRatingAvg(),
                s.getReviewCount(), s.isVerified(), distanceKm,
                l.getLatitude().doubleValue(), l.getLongitude().doubleValue(),
                l.isAvailable(), l.getQuantity());
    }
}