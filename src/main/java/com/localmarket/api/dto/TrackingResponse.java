package com.localmarket.api.dto;

import com.localmarket.api.domain.DeliveryStatus;
import com.localmarket.api.domain.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;

public record TrackingResponse(
        Long orderId,
        OrderStatus orderStatus,
        DeliveryStatus deliveryStatus,
        String driverName,
        String driverPhone,
        String vehicle,
        double progress,
        int secondsRemaining,
        LocalDateTime eta,
        Double driverLat,
        Double driverLng,
        double storeLat,
        double storeLng,
        double destLat,
        double destLng,
        List<double[]> route) {
}