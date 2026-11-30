package com.localmarket.api.provider;

import com.localmarket.api.domain.PaymentStatus;

public record PaymentResult(PaymentStatus status, String reference) {
}