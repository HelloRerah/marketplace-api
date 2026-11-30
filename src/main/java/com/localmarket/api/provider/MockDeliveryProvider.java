package com.localmarket.api.provider;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Component;

@Component
public class MockDeliveryProvider implements DeliveryProvider {

    private static final List<DriverInfo> DRIVERS = List.of(
            new DriverInfo("Themba Nkuna", "+27 82 555 0141", "White Toyota Quest"),
            new DriverInfo("Rudzani Mulaudzi", "+27 82 555 0162", "Silver Nissan NP200"),
            new DriverInfo("Katlego Phala", "+27 82 555 0187", "Blue Honda Ballade"),
            new DriverInfo("Boitumelo Sehlako", "+27 82 555 0123", "Red Suzuki Swift"));

    @Override
    public BigDecimal quote(double distanceKm) {
        // R20 base plus R6 per km, rounded to whole rands
        BigDecimal fee = BigDecimal.valueOf(20).add(BigDecimal.valueOf(6).multiply(BigDecimal.valueOf(distanceKm)));
        return fee.setScale(0, RoundingMode.HALF_UP).setScale(2);
    }

    @Override
    public DriverInfo assignDriver() {
        return DRIVERS.get(ThreadLocalRandom.current().nextInt(DRIVERS.size()));
    }

    @Override
    public List<double[]> route(double fromLat, double fromLng, double toLat, double toLng) {
        // A gently curved path of 24 points, so the map shows a believable route
        int points = 24;
        List<double[]> route = new ArrayList<>();
        for (int i = 0; i < points; i++) {
            double t = i / (double) (points - 1);
            double bend = Math.sin(Math.PI * t) * 0.0012;
            route.add(new double[] {
                fromLat + (toLat - fromLat) * t + bend,
                fromLng + (toLng - fromLng) * t - bend });
        }
        return route;
    }
}