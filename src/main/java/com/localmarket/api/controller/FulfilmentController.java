package com.localmarket.api.controller;

import com.localmarket.api.dto.SellerOrderResponse;
import com.localmarket.api.dto.TrackingResponse;
import com.localmarket.api.dto.UpdateStatusRequest;
import com.localmarket.api.service.FulfilmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FulfilmentController {

    private final FulfilmentService fulfilmentService;

    public FulfilmentController(FulfilmentService fulfilmentService) {
        this.fulfilmentService = fulfilmentService;
    }

    @GetMapping("/seller/orders")
    public List<SellerOrderResponse> sellerOrders(@AuthenticationPrincipal Jwt jwt) {
        return fulfilmentService.sellerOrders(userId(jwt));
    }

    @PatchMapping("/seller/orders/{id}/status")
    public SellerOrderResponse updateStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                            @Valid @RequestBody UpdateStatusRequest request) {
        return fulfilmentService.updateStatus(userId(jwt), id, request.status());
    }

    @GetMapping("/orders/{id}/tracking")
    public TrackingResponse tracking(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return fulfilmentService.tracking(userId(jwt), id);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}