package com.localmarket.api.service;

import com.localmarket.api.domain.CustomerOrder;
import com.localmarket.api.domain.OrderStatus;
import com.localmarket.api.domain.Review;
import com.localmarket.api.domain.Store;
import com.localmarket.api.dto.CreateReviewRequest;
import com.localmarket.api.dto.ReviewResponse;
import com.localmarket.api.exception.ApiException;
import com.localmarket.api.repository.CustomerOrderRepository;
import com.localmarket.api.repository.ReviewRepository;
import com.localmarket.api.repository.StoreRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CustomerOrderRepository orderRepository;
    private final StoreRepository storeRepository;

    public ReviewService(ReviewRepository reviewRepository, CustomerOrderRepository orderRepository,
                         StoreRepository storeRepository) {
        this.reviewRepository = reviewRepository;
        this.orderRepository = orderRepository;
        this.storeRepository = storeRepository;
    }

    @Transactional
    public ReviewResponse create(Long buyerId, Long orderId, CreateReviewRequest request) {
        CustomerOrder order = orderRepository.findById(orderId)
                .filter(o -> o.getBuyer().getId().equals(buyerId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new ApiException(HttpStatus.CONFLICT, "You can review an order once it is completed");
        }
        if (reviewRepository.existsByOrderId(orderId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already reviewed this order");
        }

        Store store = order.getStore();
        Review review = new Review();
        review.setOrder(order);
        review.setBuyer(order.getBuyer());
        review.setStore(store);
        review.setRating(request.rating());
        if (request.tags() != null && !request.tags().isEmpty()) {
            review.setTags(String.join(",", request.tags().stream().map(t -> t.replace(",", " ")).toList()));
        }
        review.setComment(request.comment());
        Review saved = reviewRepository.save(review);

        // Fold the new rating into the store's running average
        int oldCount = store.getReviewCount();
        BigDecimal total = store.getRatingAvg().multiply(BigDecimal.valueOf(oldCount))
                .add(BigDecimal.valueOf(request.rating()));
        store.setReviewCount(oldCount + 1);
        store.setRatingAvg(total.divide(BigDecimal.valueOf(oldCount + 1), 1, RoundingMode.HALF_UP));

        return ReviewResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> forStore(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Store not found");
        }
        return reviewRepository.findByStoreIdOrderByCreatedAtDesc(storeId).stream()
                .map(ReviewResponse::from)
                .toList();
    }

    @Transactional
    public ReviewResponse reply(Long ownerId, Long reviewId, String reply) {
        Review review = reviewRepository.findById(reviewId)
                .filter(r -> r.getStore().getOwner().getId().equals(ownerId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Review not found"));
        if (review.getSellerReply() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already replied to this review");
        }
        review.setSellerReply(reply.trim());
        review.setSellerRepliedAt(LocalDateTime.now());
        return ReviewResponse.from(review);
    }
}