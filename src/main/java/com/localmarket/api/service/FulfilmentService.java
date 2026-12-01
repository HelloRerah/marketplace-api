package com.localmarket.api.service;

import com.localmarket.api.domain.CustomerOrder;
import com.localmarket.api.domain.Delivery;
import com.localmarket.api.domain.DeliveryStatus;
import com.localmarket.api.domain.FulfilmentType;
import com.localmarket.api.domain.Listing;
import com.localmarket.api.domain.OrderItem;
import com.localmarket.api.domain.OrderStatus;
import com.localmarket.api.domain.Payment;
import com.localmarket.api.domain.PaymentStatus;
import com.localmarket.api.domain.Store;
import com.localmarket.api.dto.OrderResponse;
import com.localmarket.api.dto.SellerOrderResponse;
import com.localmarket.api.dto.TrackingResponse;
import com.localmarket.api.exception.ApiException;
import com.localmarket.api.provider.DeliveryProvider;
import com.localmarket.api.provider.DriverInfo;
import com.localmarket.api.repository.CustomerOrderRepository;
import com.localmarket.api.repository.DeliveryRepository;
import com.localmarket.api.repository.PaymentRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;


@Service
public class FulfilmentService {

    private final CustomerOrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final DeliveryRepository deliveryRepository;
    private final DeliveryProvider deliveryProvider;
    private final int tripSeconds;

    public FulfilmentService(CustomerOrderRepository orderRepository, PaymentRepository paymentRepository,
                             DeliveryRepository deliveryRepository, DeliveryProvider deliveryProvider,
                             @Value("${app.delivery.demo-seconds:120}") int tripSeconds) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.deliveryRepository = deliveryRepository;
        this.deliveryProvider = deliveryProvider;
        this.tripSeconds = tripSeconds;
    }

    @Transactional(readOnly = true)
    public List<SellerOrderResponse> sellerOrders(Long ownerId) {
        return orderRepository.findByStoreOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(this::toSellerResponse)
                .toList();
    }

    @Transactional
    public SellerOrderResponse updateStatus(Long ownerId, Long orderId, OrderStatus target) {
        CustomerOrder order = orderRepository.findById(orderId)
                .filter(o -> o.getStore().getOwner().getId().equals(ownerId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));

        OrderStatus current = order.getStatus();
        boolean isDelivery = order.getFulfilmentType() == FulfilmentType.DELIVERY;

        switch (target) {
            case ACCEPTED -> {
                requireCurrent(current, OrderStatus.PLACED, target);
                order.setStatus(OrderStatus.ACCEPTED);
            }
            case REJECTED -> {
                requireCurrent(current, OrderStatus.PLACED, target);
                restock(order);
                order.setStatus(OrderStatus.REJECTED);
            }
            case READY -> {
                requireCurrent(current, OrderStatus.ACCEPTED, target);
                if (isDelivery) {
                    dispatch(order);
                } else {
                    order.setStatus(OrderStatus.READY);
                }
            }
            case COMPLETED -> {
                requireCurrent(current, OrderStatus.READY, target);
                complete(order);
            }
            default -> throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Sellers can set ACCEPTED, REJECTED, READY or COMPLETED");
        }
        return toSellerResponse(order);
    }

    @Transactional
    public TrackingResponse tracking(Long userId, Long orderId) {
        CustomerOrder order = orderRepository.findById(orderId)
                .filter(o -> o.getBuyer().getId().equals(userId)
                        || o.getStore().getOwner().getId().equals(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
        if (order.getFulfilmentType() != FulfilmentType.DELIVERY) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This order has no delivery");
        }

        Store store = order.getStore();
        double storeLat = store.getLatitude().doubleValue();
        double storeLng = store.getLongitude().doubleValue();
        double destLat = order.getDeliveryLat().doubleValue();
        double destLng = order.getDeliveryLng().doubleValue();
        List<double[]> route = deliveryProvider.route(storeLat, storeLng, destLat, destLng);

        Delivery d = deliveryRepository.findByOrderId(orderId).orElse(null);
        if (d == null) {
            // Not dispatched yet: nothing is moving
            return new TrackingResponse(orderId, order.getStatus(), null, null, null, null,
                    0, 0, null, null, null, storeLat, storeLng, destLat, destLng, route);
        }

        // Where is the driver? Work it out from how long ago the trip started.
        double elapsed = Duration.between(d.getStartedAt(), LocalDateTime.now()).toMillis() / 1000.0;
        double progress = Math.min(1.0, Math.max(0.0, elapsed / d.getDurationSeconds()));
        DeliveryStatus status = progress >= 1.0 ? DeliveryStatus.DELIVERED
                : (progress < 0.15 ? DeliveryStatus.PICKING_UP : DeliveryStatus.ON_THE_WAY);
        if (d.getStatus() != status) {
            d.setStatus(status);
        }
        if (progress >= 1.0 && order.getStatus() == OrderStatus.OUT_FOR_DELIVERY) {
            complete(order);
        }

        double moved = progress < 0.15 ? 0.0 : (progress - 0.15) / 0.85;
        double[] position = pointAlong(route, moved);
        int remaining = (int) Math.max(0, Math.ceil(d.getDurationSeconds() - elapsed));

        return new TrackingResponse(orderId, order.getStatus(), status, d.getDriverName(), d.getDriverPhone(),
                d.getVehicle(), progress, remaining, d.getEta(), position[0], position[1],
                storeLat, storeLng, destLat, destLng, route);
    }
    
        // Every 5 seconds: complete any delivery whose trip time has run out,
    // even if nobody is watching the tracking screen
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void completeFinishedDeliveries() {
        LocalDateTime now = LocalDateTime.now();
        for (Delivery d : deliveryRepository.findByOrderStatus(OrderStatus.OUT_FOR_DELIVERY)) {
            LocalDateTime arrival = d.getStartedAt().plusSeconds(d.getDurationSeconds());
            if (!now.isBefore(arrival)) {
                d.setStatus(DeliveryStatus.DELIVERED);
                complete(d.getOrder());
            }
        }
    }

    private void dispatch(CustomerOrder order) {
        DriverInfo driver = deliveryProvider.assignDriver();
        LocalDateTime now = LocalDateTime.now();

        Delivery d = new Delivery();
        d.setOrder(order);
        d.setProvider("MOCK");
        d.setStatus(DeliveryStatus.PICKING_UP);
        d.setFee(order.getDeliveryFee());
        d.setDriverName(driver.name());
        d.setDriverPhone(driver.phone());
        d.setVehicle(driver.vehicle());
        d.setProviderRef("MOCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        d.setStartedAt(now);
        d.setDurationSeconds(tripSeconds);
        d.setEta(now.plusSeconds(tripSeconds));
        deliveryRepository.save(d);

        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
    }

    private void complete(CustomerOrder order) {
        order.setStatus(OrderStatus.COMPLETED);
        // Cash is settled when the order is handed over
        paymentRepository.findByOrderId(order.getId()).ifPresent(p -> {
            if (p.getStatus() == PaymentStatus.PENDING) {
                p.setStatus(PaymentStatus.PAID);
            }
        });
    }

    private void restock(CustomerOrder order) {
        for (OrderItem item : order.getItems()) {
            Listing l = item.getListing();
            if (l.getQuantity() != null) {
                l.setQuantity(l.getQuantity() + item.getQuantity());
                l.setAvailable(true);
            }
        }
    }

    private void requireCurrent(OrderStatus current, OrderStatus expected, OrderStatus target) {
        if (current != expected) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Order is " + current + " and can't be set to " + target);
        }
    }

    private SellerOrderResponse toSellerResponse(CustomerOrder o) {
        Payment payment = paymentRepository.findByOrderId(o.getId()).orElse(null);
        return new SellerOrderResponse(OrderResponse.from(o, payment),
                o.getBuyer().getFullName(), o.getBuyer().getPhone());
    }

    // Position a fraction (0 to 1) of the way along a polyline
    private static double[] pointAlong(List<double[]> route, double fraction) {
        int segments = route.size() - 1;
        double scaled = Math.min(Math.max(fraction, 0.0), 1.0) * segments;
        int i = Math.min((int) scaled, segments - 1);
        double f = scaled - i;
        double[] a = route.get(i);
        double[] b = route.get(i + 1);
        return new double[] { a[0] + (b[0] - a[0]) * f, a[1] + (b[1] - a[1]) * f };
    }
}