package com.localmarket.api.dto;

import com.localmarket.api.domain.Review;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public record ReviewResponse(
        Long id,
        int rating,
        List<String> tags,
        String comment,
        String reviewerName,
        boolean verifiedPurchase,
        LocalDateTime createdAt,
        String sellerReply,
        LocalDateTime sellerRepliedAt) {

    public static ReviewResponse from(Review r) {
        List<String> tags = (r.getTags() == null || r.getTags().isBlank()) ? List.of()
                : Arrays.stream(r.getTags().split(",")).map(String::trim).filter(t -> !t.isEmpty()).toList();
        return new ReviewResponse(r.getId(), r.getRating(), tags, r.getComment(),
                displayName(r.getBuyer().getFullName()), true, r.getCreatedAt(),
                r.getSellerReply(), r.getSellerRepliedAt());
    }

    // "Ayanda Dlamini" becomes "Ayanda D."
    private static String displayName(String fullName) {
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length < 2) {
            return parts[0];
        }
        return parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
    }
}