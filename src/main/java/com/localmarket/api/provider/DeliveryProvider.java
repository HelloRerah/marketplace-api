package com.localmarket.api.provider;

import java.math.BigDecimal;

public interface DeliveryProvider {

    BigDecimal quote(double distanceKm);
}
