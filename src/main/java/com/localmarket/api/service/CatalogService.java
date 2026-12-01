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
import com.localmarket.api.provider.RankItem;
import com.localmarket.api.provider.SemanticRanker;
import com.localmarket.api.repository.CategoryRepository;
import com.localmarket.api.repository.ListingRepository;
import com.localmarket.api.repository.StoreRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {

    private static final Logger log = LoggerFactory.getLogger(CatalogService.class);
    private static final int MAX_SMART_RESULTS = 8;

    // A listing and its distance from the buyer
    private record Hit(Listing listing, double km) {
    }

    private final ListingRepository listingRepository;
    private final StoreRepository storeRepository;
    private final CategoryRepository categoryRepository;
    private final SemanticRanker ranker;
    private final double margin;

    public CatalogService(ListingRepository listingRepository, StoreRepository storeRepository,
                          CategoryRepository categoryRepository, SemanticRanker ranker,
                          @Value("${app.ai.margin:0.06}") double margin) {
        this.listingRepository = listingRepository;
        this.storeRepository = storeRepository;
        this.categoryRepository = categoryRepository;
        this.ranker = ranker;
        this.margin = margin;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ListingSummary> search(double lat, double lng, double radiusKm,
                                       Long categoryId, ListingType type, String q, boolean smart) {
        // 1. Rough square around the user, done in SQL
        double latDelta = radiusKm / 111.0;
        double lngDelta = radiusKm / (111.0 * Math.cos(Math.toRadians(lat)));
        List<Listing> candidates = listingRepository.findInBox(ListingStatus.ACTIVE,
                BigDecimal.valueOf(lat - latDelta), BigDecimal.valueOf(lat + latDelta),
                BigDecimal.valueOf(lng - lngDelta), BigDecimal.valueOf(lng + lngDelta));

        String needle = (q == null || q.isBlank()) ? null : q.trim().toLowerCase(Locale.ROOT);

        // 2. Exact filters and true distance
        List<Hit> hits = candidates.stream()
                .filter(l -> categoryId == null || l.getCategory().getId().equals(categoryId))
                .filter(l -> type == null || l.getType() == type)
                .map(l -> new Hit(l, distanceKm(lat, lng,
                        l.getLatitude().doubleValue(), l.getLongitude().doubleValue())))
                .filter(h -> h.km() <= radiusKm)
                .toList();

        // 3. Smart search: rank by meaning. If the AI service fails, carry on with keywords.
        if (smart && needle != null) {
            List<ListingSummary> smartResult = smartSearch(q.trim(), hits);
            if (smartResult != null) {
                return smartResult;
            }
        }

        // 4. Plain keyword search, nearest first
        return hits.stream()
                .filter(h -> needle == null
                        || h.listing().getTitle().toLowerCase(Locale.ROOT).contains(needle)
                        || h.listing().getStore().getName().toLowerCase(Locale.ROOT).contains(needle))
                .map(h -> ListingSummary.from(h.listing(), h.km()))
                .sorted(Comparator.comparingDouble(ListingSummary::distanceKm))
                .toList();
    }

    // Returns the best matches by meaning, or null if the AI service could not be used
    private List<ListingSummary> smartSearch(String query, List<Hit> hits) {
        if (hits.isEmpty()) {
            return List.of();
        }
        try {
            List<RankItem> items = hits.stream()
                    .map(h -> new RankItem(h.listing().getId(), describe(h.listing())))
                    .toList();
            Map<Long, Double> scores = ranker.rank(query, items);
            if (scores.isEmpty()) {
                return null;
            }

            double best = scores.values().stream().max(Double::compare).orElse(0.0);
            List<ListingSummary> result = hits.stream()
                    .filter(h -> scores.containsKey(h.listing().getId()))
                    .filter(h -> scores.get(h.listing().getId()) >= best - margin)
                    .sorted(Comparator.comparingDouble((Hit h) -> scores.get(h.listing().getId())).reversed())
                    .limit(MAX_SMART_RESULTS)
                    .map(h -> ListingSummary.from(h.listing(), h.km()))
                    .toList();
            log.info("Smart search '{}': best score {}, kept {} of {}", query,
                    String.format("%.3f", best), result.size(), hits.size());
            return result;
        } catch (RuntimeException e) {
            log.warn("AI service unavailable, using keyword search instead: {}", e.getMessage());
            return null;
        }
    }

    // The sentence the AI reads for each listing
    private static String describe(Listing l) {
        StringBuilder sb = new StringBuilder(l.getTitle()).append(". ")
                .append(l.getCategory().getName()).append(". ");
        if (l.getDescription() != null && !l.getDescription().isBlank()) {
            sb.append(l.getDescription()).append(" ");
        }
        return sb.append("Sold by ").append(l.getStore().getName()).append(".").toString();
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