package com.fooddelivery.restaurant.catalog;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface MenuItemRepository extends JpaRepository<MenuItem, UUID> {

    Page<MenuItem> findByRestaurantId(UUID restaurantId, Pageable pageable);

    Optional<MenuItem> findByIdAndRestaurantId(UUID id, UUID restaurantId);
}
