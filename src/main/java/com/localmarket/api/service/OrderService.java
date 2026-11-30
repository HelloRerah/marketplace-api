package com.localmarket.api.service;

import com.localmarket.api.domain.CustomerOrder;
import com.localmarket.api.domain.FulfilmentType;
import com.localmarket.api.domain.Listing;
import com.localmarket.api.domain.ListingStatus;
import com.localmarket.api.domain.OrderItem;
import com.localmarket.api.domain.Payment;
import com.localmarket.api.domain.Store;
import com.localmarket.api.dto.OrderItemRequest;
import com.localmarket.api.dto.OrderResponse;
import com.localmarket.api.dto.PlaceOrderRequest;
import com.localmarket.api.exception.ApiException;
import com.localmarket.api.provider.DeliveryProvider;
import com.localmarket.api.provider.PaymentProvider;
import com.localmarket.api.provider.PaymentResult;
import com.localmarket.api.repository.CustomerOrderRepository;
import com.localmarket.api.repository.ListingRepository;
import com.localmarket.api.repository.PaymentRepository;
import com.localmarket.api.repository.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final ListingRepository listingRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final PaymentProvider paymentProvider;
    private final DeliveryProvider deliveryProvider;

    public OrderService(CustomerOrderRepository orderRepository, ListingRepository listingRepository,
                        PaymentRepository paymentRepository, UserRepository userRepository,
                        PaymentProvider paymentProvider, DeliveryProvider deliveryProvider) {
        this.orderRepository = orderRepository;
        this.listingRepository = listingRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.paymentProvider = paymentProvider;
        this.deliveryProvider = deliveryProvider;
    }

    @Transactional
    public OrderResponse place(Long buyerId, PlaceOrderRequest request) {
        // 1. Load every listing and make sure it can be bought
        List<Listing> listings = new ArrayList<>();
        for (OrderItemRequest item : request.items()) {
            Listing listing = listingRepository.findById(item.listingId())
                    .filter(l -> l.getStatus() == ListingStatus.ACTIVE && l.isAvailable())
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                            "Listing " + item.listingId() + " is not available"));
            listings.add(listing);
        }

        // 2. One store per order
        Store store = listings.get(0).getStore();
        for (Listing l : listings) {
            if (!l.getStore().getId().equals(store.getId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "An order can only contain items from one store");
            }
        }
        if (store.getOwner().getId().equals(buyerId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can't order from your own store");
        }

        // 3. Items, stock and subtotal
        CustomerOrder order = new CustomerOrder();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (int i = 0; i < listings.size(); i++) {
            Listing l = listings.get(i);
            int qty = request.items().get(i).quantity();

            if (l.getQuantity() != null) {
                if (qty > l.getQuantity()) {
                    throw new ApiException(HttpStatus.CONFLICT,
                            "Only " + l.getQuantity() + " left of " + l.getTitle());
                }
                l.setQuantity(l.getQuantity() - qty);
                if (l.getQuantity() == 0) {
                    l.setAvailable(false);
                }
            }

            OrderItem item = new OrderItem();
            item.setListing(l);
            item.setTitleSnapshot(l.getTitle());
            item.setUnitPriceSnapshot(l.getPrice());
            item.setQuantity(qty);
            order.addItem(item);

            subtotal = subtotal.add(l.getPrice().multiply(BigDecimal.valueOf(qty)));
        }

        // 4. Delivery fee, if it is a delivery
        BigDecimal deliveryFee = BigDecimal.ZERO;
        if (request.fulfilmentType() == FulfilmentType.DELIVERY) {
            if (request.deliveryAddress() == null || request.deliveryAddress().isBlank()
                    || request.deliveryLat() == null || request.deliveryLng() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Delivery address and location are required");
            }
            double km = CatalogService.distanceKm(store.getLatitude().doubleValue(),
                    store.getLongitude().doubleValue(), request.deliveryLat(), request.deliveryLng());
            double radius = store.getDeliveryRadiusKm().doubleValue();
            if (km > radius) {
                throw new ApiException(HttpStatus.BAD_REQUEST, String.format(
                        "This seller delivers within %.1f km. You are %.1f km away.", radius, km));
            }
            deliveryFee = deliveryProvider.quote(km);
            order.setDeliveryAddress(request.deliveryAddress().trim());
            order.setDeliveryLat(BigDecimal.valueOf(request.deliveryLat()));
            order.setDeliveryLng(BigDecimal.valueOf(request.deliveryLng()));
        }

        // 5. Save the order
        order.setBuyer(userRepository.getReferenceById(buyerId));
        order.setStore(store);
        order.setFulfilmentType(request.fulfilmentType());
        order.setPreferredDate(request.preferredDate());
        order.setSubtotal(subtotal);
        order.setDeliveryFee(deliveryFee);
        order.setTotal(subtotal.add(deliveryFee));
        CustomerOrder saved = orderRepository.save(order);

        // 6. Simulated payment
        PaymentResult result = paymentProvider.charge(saved.getTotal(), request.paymentMethod());
        Payment payment = new Payment();
        payment.setOrder(saved);
        payment.setMethod(request.paymentMethod());
        payment.setStatus(result.status());
        payment.setAmount(saved.getTotal());
        payment.setProviderRef(result.reference());
        paymentRepository.save(payment);

        return OrderResponse.from(saved, payment);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> mine(Long buyerId) {
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId).stream()
                .map(o -> OrderResponse.from(o, paymentRepository.findByOrderId(o.getId()).orElse(null)))
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long userId, Long orderId) {
        CustomerOrder order = orderRepository.findById(orderId)
                .filter(o -> o.getBuyer().getId().equals(userId)
                        || o.getStore().getOwner().getId().equals(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        return OrderResponse.from(order, payment);
    }
}