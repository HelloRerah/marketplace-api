package com.localmarket.api.provider;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class MockDeliveryProvider implements DeliveryProvider {

    @Override
    public BigDecimal quote(double distanceKm) {
        // R20 base plus R6 per km, rounded to whole rands
        BigDecimal fee = BigDecimal.valueOf(20).add(BigDecimal.valueOf(6).multiply(BigDecimal.valueOf(distanceKm)));
        return fee.setScale(0, RoundingMode.HALF_UP).setScale(2);
    }
}