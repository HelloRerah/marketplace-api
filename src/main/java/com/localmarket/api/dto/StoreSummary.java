package com.localmarket.api.dto;

import com.localmarket.api.domain.Store;
import java.math.BigDecimal;

public record StoreSummary(
        Long id,
        String name,
        String addressText,
        BigDecimal ratingAvg,
        int reviewCount,
        boolean verified,
        boolean open,
        String pickupHours,
        BigDecimal deliveryRadiusKm) {

    public static StoreSummary from(Store s) {
        return new StoreSummary(s.getId(), s.getName(), s.getAddressText(), s.getRatingAvg(),
                s.getReviewCount(), s.isVerified(), s.isOpen(), s.getPickupHours(),
                s.getDeliveryRadiusKm());
    }
}