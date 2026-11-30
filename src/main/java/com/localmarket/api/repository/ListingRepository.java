package com.localmarket.api.repository;

import com.localmarket.api.domain.Listing;
import com.localmarket.api.domain.ListingStatus;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    @Query("""
            select l from Listing l
            join fetch l.store
            join fetch l.category
            where l.status = :status
              and l.available = true
              and l.latitude between :minLat and :maxLat
              and l.longitude between :minLng and :maxLng
            """)
    List<Listing> findInBox(@Param("status") ListingStatus status,
                            @Param("minLat") BigDecimal minLat,
                            @Param("maxLat") BigDecimal maxLat,
                            @Param("minLng") BigDecimal minLng,
                            @Param("maxLng") BigDecimal maxLng);

    List<Listing> findByStoreIdAndStatus(Long storeId, ListingStatus status);
}