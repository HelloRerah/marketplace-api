package com.localmarket.api.controller;

import com.localmarket.api.dto.CreateReviewRequest;
import com.localmarket.api.dto.ReplyRequest;
import com.localmarket.api.dto.ReviewResponse;
import com.localmarket.api.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/orders/{orderId}/review")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId,
                                 @Valid @RequestBody CreateReviewRequest request) {
        return reviewService.create(userId(jwt), orderId, request);
    }

    @GetMapping("/stores/{storeId}/reviews")
    public List<ReviewResponse> forStore(@PathVariable Long storeId) {
        return reviewService.forStore(storeId);
    }

    @PostMapping("/reviews/{reviewId}/reply")
    public ReviewResponse reply(@AuthenticationPrincipal Jwt jwt, @PathVariable Long reviewId,
                                @Valid @RequestBody ReplyRequest request) {
        return reviewService.reply(userId(jwt), reviewId, request.reply());
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}