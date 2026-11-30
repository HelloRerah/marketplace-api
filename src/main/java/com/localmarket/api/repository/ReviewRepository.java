package com.localmarket.api.repository;

import com.localmarket.api.domain.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByStoreIdOrderByCreatedAtDesc(Long storeId);

    boolean existsByOrderId(Long orderId);
}