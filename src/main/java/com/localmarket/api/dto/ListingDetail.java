package com.localmarket.api.dto;

import com.localmarket.api.domain.Listing;
import com.localmarket.api.domain.ListingType;
import java.math.BigDecimal;

public record ListingDetail(
        Long id,
        String title,
        String description,
        BigDecimal price,
        ListingType type,
        String itemCondition,
        Integer quantity,
        String badge,
        String categoryName,
        StoreSummary store,
        double latitude,
        double longitude) {

    public static ListingDetail from(Listing l) {
        return new ListingDetail(l.getId(), l.getTitle(), l.getDescription(), l.getPrice(),
                l.getType(), l.getItemCondition(), l.getQuantity(), l.getBadge(),
                l.getCategory().getName(), StoreSummary.from(l.getStore()),
                l.getLatitude().doubleValue(), l.getLongitude().doubleValue());
    }
}