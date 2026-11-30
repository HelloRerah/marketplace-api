package com.localmarket.api.dto;

public record SellerOrderResponse(OrderResponse order, String buyerName, String buyerPhone) {
}