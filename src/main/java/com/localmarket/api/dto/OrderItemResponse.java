package com.localmarket.api.dto;

import java.math.BigDecimal;

public record OrderItemResponse(String title, BigDecimal unitPrice, int quantity) {
}