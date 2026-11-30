package com.localmarket.api.provider;

import com.localmarket.api.domain.PaymentMethod;
import com.localmarket.api.domain.PaymentStatus;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MockPaymentProvider implements PaymentProvider {

    @Override
    public PaymentResult charge(BigDecimal amount, PaymentMethod method) {
        // Cash is paid on collection or delivery, so it stays pending
        PaymentStatus status = method == PaymentMethod.CASH ? PaymentStatus.PENDING : PaymentStatus.PAID;
        String reference = "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResult(status, reference);
    }
}