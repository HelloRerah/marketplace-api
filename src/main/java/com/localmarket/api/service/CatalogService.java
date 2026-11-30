package com.localmarket.api.service;

import com.localmarket.api.domain.Listing;
import com.localmarket.api.domain.ListingStatus;
import com.localmarket.api.domain.ListingType;
import com.localmarket.api.domain.Store;
import com.localmarket.api.dto.CategoryResponse;
import com.localmarket.api.dto.ListingDetail;
import com.localmarket.api.dto.ListingSummary;
import com.localmarket.api.dto.StoreDetail;
import com.localmarket.api.exception.ApiException;
import com.localmarket.api.repository.CategoryRepository;
import com.localmarket.api.repository.ListingRepository;
import com.localmarket.api.repository.StoreRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {

    private final ListingRepository listingRepository;
    private final StoreRepository storeRepository;
    private final CategoryRepository categoryRepository;

    public CatalogService(ListingRepository listingRepository, StoreRepository storeRepository,
                          CategoryRepository categoryRepository) {
        this.listingRepository = listingRepository;
        this.storeRepository = storeRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ListingSummary> search(double lat, double lng, double radiusKm,
                                       Long categoryId, ListingType type, String q) {
        // 1. Rough square around the user, done in SQL
        double latDelta = radiusKm / 111.0;
        double lngDelta = radiusKm / (111.0 * Math.cos(Math.toRadians(lat)));
        List<Listing> candidates = listingRepository.findInBox(ListingStatus.ACTIVE,
                BigDecimal.valueOf(lat - latDelta), BigDecimal.valueOf(lat + latDelta),
                BigDecimal.valueOf(lng - lngDelta), BigDecimal.valueOf(lng + lngDelta));

        String needle = (q == null || q.isBlank()) ? null : q.trim().toLowerCase(Locale.ROOT);

        // 2. Exact filters, true distance, nearest first
        return candidates.stream()
                .filter(l -> categoryId == null || l.getCategory().getId().equals(categoryId))
                .filter(l -> type == null || l.getType() == type)
                .filter(l -> needle == null
                        || l.getTitle().toLowerCase(Locale.ROOT).contains(needle)
                        || l.getStore().getName().toLowerCase(Locale.ROOT).contains(needle))
                .map(l -> ListingSummary.from(l, distanceKm(lat, lng,
                        l.getLatitude().doubleValue(), l.getLongitude().doubleValue())))
                .filter(s -> s.distanceKm() <= radiusKm)
                .sorted(Comparator.comparingDouble(ListingSummary::distanceKm))
                .toList();
    }

    @Transactional(readOnly = true)
    public ListingDetail getListing(Long id) {
        Listing listing = listingRepository.findById(id)
                .filter(l -> l.getStatus() == ListingStatus.ACTIVE)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Listing not found"));
        return ListingDetail.from(listing);
    }

    @Transactional(readOnly = true)
    public StoreDetail getStore(Long id) {
        Store s = storeRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Store not found"));
        List<ListingSummary> listings = listingRepository
                .findByStoreIdAndStatus(id, ListingStatus.ACTIVE).stream()
                .map(l -> ListingSummary.from(l, null))
                .toList();
        return new StoreDetail(s.getId(), s.getName(), s.getDescription(), s.getAddressText(),
                s.getLatitude().doubleValue(), s.getLongitude().doubleValue(),
                s.getCategory().getName(), s.getPickupHours(), s.getDeliveryRadiusKm(),
                s.isOpen(), s.isVerified(), s.getRatingAvg(), s.getReviewCount(), listings);
    }

    // Haversine formula: straight-line distance between two points on Earth, in km
    static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double km = r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(km * 10.0) / 10.0;
    }
}