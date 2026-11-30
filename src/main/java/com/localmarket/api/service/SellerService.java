package com.localmarket.api.service;

import com.localmarket.api.domain.Category;
import com.localmarket.api.domain.Listing;
import com.localmarket.api.domain.ListingStatus;
import com.localmarket.api.domain.ListingType;
import com.localmarket.api.domain.Store;
import com.localmarket.api.dto.CreateStoreRequest;
import com.localmarket.api.dto.ListingDetail;
import com.localmarket.api.dto.ListingRequest;
import com.localmarket.api.dto.StoreDetail;
import com.localmarket.api.exception.ApiException;
import com.localmarket.api.repository.CategoryRepository;
import com.localmarket.api.repository.ListingRepository;
import com.localmarket.api.repository.StoreRepository;
import com.localmarket.api.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerService {

    private final StoreRepository storeRepository;
    private final ListingRepository listingRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CatalogService catalogService;

    public SellerService(StoreRepository storeRepository, ListingRepository listingRepository,
                         CategoryRepository categoryRepository, UserRepository userRepository,
                         CatalogService catalogService) {
        this.storeRepository = storeRepository;
        this.listingRepository = listingRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.catalogService = catalogService;
    }

    @Transactional
    public StoreDetail createStore(Long ownerId, CreateStoreRequest r) {
        if (storeRepository.existsByOwnerId(ownerId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have a store");
        }
        Category category = categoryRepository.findById(r.categoryId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown category"));

        Store s = new Store();
        s.setOwner(userRepository.getReferenceById(ownerId));
        s.setCategory(category);
        s.setName(r.name().trim());
        s.setDescription(r.description());
        s.setAddressText(r.addressText());
        s.setLatitude(scaled(r.latitude(), 6));
        s.setLongitude(scaled(r.longitude(), 6));
        s.setPickupHours(r.pickupHours());
        s.setDeliveryRadiusKm(scaled(r.deliveryRadiusKm() == null ? 5.0 : r.deliveryRadiusKm(), 1));
        Store saved = storeRepository.save(s);
        return catalogService.getStore(saved.getId());
    }

    @Transactional(readOnly = true)
    public StoreDetail myStore(Long ownerId) {
        Store s = storeRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "You don't have a store yet"));
        return catalogService.getStore(s.getId());
    }

    @Transactional
    public ListingDetail createListing(Long ownerId, ListingRequest r) {
        Store store = storeRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Create your store first"));
        Listing l = new Listing();
        l.setStore(store);
        apply(l, r, store);
        return ListingDetail.from(listingRepository.save(l));
    }

    @Transactional
    public ListingDetail updateListing(Long ownerId, Long listingId, ListingRequest r) {
        Listing l = ownedListing(ownerId, listingId);
        apply(l, r, l.getStore());
        return ListingDetail.from(l);
    }

    @Transactional
    public void removeListing(Long ownerId, Long listingId) {
        ownedListing(ownerId, listingId).setStatus(ListingStatus.REMOVED);
    }

    private Listing ownedListing(Long ownerId, Long listingId) {
        return listingRepository.findById(listingId)
                .filter(l -> l.getStatus() == ListingStatus.ACTIVE
                        && l.getStore().getOwner().getId().equals(ownerId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Listing not found"));
    }

    private void apply(Listing l, ListingRequest r, Store store) {
        Category category = r.categoryId() == null ? store.getCategory()
                : categoryRepository.findById(r.categoryId())
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown category"));
        boolean isService = r.type() == ListingType.SERVICE;
        if (!isService && r.quantity() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Quantity is required for products");
        }

        l.setCategory(category);
        l.setType(r.type());
        l.setTitle(r.title().trim());
        l.setDescription(r.description());
        l.setPrice(r.price().setScale(2, RoundingMode.HALF_UP));
        l.setItemCondition(r.itemCondition());
        l.setQuantity(isService ? null : r.quantity());
        l.setAvailable(isService || r.quantity() > 0);
        l.setBadge(r.badge());
        l.setLatitude(store.getLatitude());
        l.setLongitude(store.getLongitude());
    }

    private static BigDecimal scaled(double value, int scale) {
        return BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP);
    }
}