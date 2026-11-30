package com.localmarket.api.repository;

import com.localmarket.api.domain.CustomerOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<CustomerOrder> findByStoreOwnerIdOrderByCreatedAtDesc(Long ownerId);
}