package com.localmarket.api.provider;

import java.math.BigDecimal;
import java.util.List;

public interface DeliveryProvider {

    BigDecimal quote(double distanceKm);

    DriverInfo assignDriver();

    List<double[]> route(double fromLat, double fromLng, double toLat, double toLng);
}