package com.fooddelivery.restaurant.catalog;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {

    // Written by hand: the derived "IgnoreCase" query uses upper(), which would miss the lower(area) index.
    @Query("select r from Restaurant r where lower(r.area) = lower(:area)")
    Page<Restaurant> findByArea(@Param("area") String area, Pageable pageable);
}
