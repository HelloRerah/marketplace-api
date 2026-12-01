package com.localmarket.api.repository;

import com.localmarket.api.domain.Delivery;
import com.localmarket.api.domain.OrderStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    Optional<Delivery> findByOrderId(Long orderId);

    // All deliveries whose order currently has this status
    List<Delivery> findByOrderStatus(OrderStatus status);
}