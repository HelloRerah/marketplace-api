package com.localmarket.api.controller;

import com.localmarket.api.domain.ListingType;
import com.localmarket.api.dto.CategoryResponse;
import com.localmarket.api.dto.ListingDetail;
import com.localmarket.api.dto.ListingSummary;
import com.localmarket.api.dto.StoreDetail;
import com.localmarket.api.service.CatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return catalogService.categories();
    }

    @GetMapping("/listings")
    public List<ListingSummary> listings(
            @RequestParam(defaultValue = "-23.9045") double lat,
            @RequestParam(defaultValue = "29.4689") double lng,
            @RequestParam(defaultValue = "15") double radiusKm,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) ListingType type,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean smart) {
        return catalogService.search(lat, lng, radiusKm, categoryId, type, q, smart);
    }

    @GetMapping("/listings/{id}")
    public ListingDetail listing(@PathVariable Long id) {
        return catalogService.getListing(id);
    }

    @GetMapping("/stores/{id}")
    public StoreDetail store(@PathVariable Long id) {
        return catalogService.getStore(id);
    }
}
