package com.localmarket.api.provider;

import com.localmarket.api.domain.PaymentMethod;
import java.math.BigDecimal;

public interface PaymentProvider {

    PaymentResult charge(BigDecimal amount, PaymentMethod method);
}