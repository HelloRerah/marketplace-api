package com.localmarket.api.dto;

import com.localmarket.api.domain.FulfilmentType;
import com.localmarket.api.domain.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record PlaceOrderRequest(
        @NotEmpty(message = "Add at least one item") @Valid List<OrderItemRequest> items,
        @NotNull(message = "Choose collection or delivery") FulfilmentType fulfilmentType,
        String deliveryAddress,
        Double deliveryLat,
        Double deliveryLng,
        LocalDateTime preferredDate,
        @NotNull(message = "Choose a payment method") PaymentMethod paymentMethod) {
}