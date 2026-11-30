package com.localmarket.api.dto;

import com.localmarket.api.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull(message = "Status is required") OrderStatus status) {
}