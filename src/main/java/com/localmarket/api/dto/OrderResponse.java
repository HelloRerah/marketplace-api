package com.localmarket.api.dto;

import com.localmarket.api.domain.CustomerOrder;
import com.localmarket.api.domain.FulfilmentType;
import com.localmarket.api.domain.OrderStatus;
import com.localmarket.api.domain.Payment;
import com.localmarket.api.domain.PaymentMethod;
import com.localmarket.api.domain.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        OrderStatus status,
        FulfilmentType fulfilmentType,
        Long storeId,
        String storeName,
        List<OrderItemResponse> items,
        BigDecimal subtotal,
        BigDecimal deliveryFee,
        BigDecimal total,
        String deliveryAddress,
        LocalDateTime preferredDate,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt) {

    public static OrderResponse from(CustomerOrder o, Payment p) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(i.getTitleSnapshot(), i.getUnitPriceSnapshot(), i.getQuantity()))
                .toList();
        return new OrderResponse(o.getId(), o.getStatus(), o.getFulfilmentType(),
                o.getStore().getId(), o.getStore().getName(), items,
                o.getSubtotal(), o.getDeliveryFee(), o.getTotal(),
                o.getDeliveryAddress(), o.getPreferredDate(),
                p == null ? null : p.getMethod(), p == null ? null : p.getStatus(),
                o.getCreatedAt());
    }
}
