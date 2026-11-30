package com.localmarket.api.controller;

import com.localmarket.api.dto.CreateStoreRequest;
import com.localmarket.api.dto.ListingDetail;
import com.localmarket.api.dto.ListingRequest;
import com.localmarket.api.dto.StoreDetail;
import com.localmarket.api.service.SellerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @PostMapping("/stores")
    @ResponseStatus(HttpStatus.CREATED)
    public StoreDetail createStore(@AuthenticationPrincipal Jwt jwt,
                                   @Valid @RequestBody CreateStoreRequest request) {
        return sellerService.createStore(userId(jwt), request);
    }

    @GetMapping("/stores/mine")
    public StoreDetail myStore(@AuthenticationPrincipal Jwt jwt) {
        return sellerService.myStore(userId(jwt));
    }

    @PostMapping("/stores/mine/listings")
    @ResponseStatus(HttpStatus.CREATED)
    public ListingDetail createListing(@AuthenticationPrincipal Jwt jwt,
                                       @Valid @RequestBody ListingRequest request) {
        return sellerService.createListing(userId(jwt), request);
    }

    @PutMapping("/listings/{id}")
    public ListingDetail updateListing(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                       @Valid @RequestBody ListingRequest request) {
        return sellerService.updateListing(userId(jwt), id, request);
    }

    @DeleteMapping("/listings/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeListing(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        sellerService.removeListing(userId(jwt), id);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}