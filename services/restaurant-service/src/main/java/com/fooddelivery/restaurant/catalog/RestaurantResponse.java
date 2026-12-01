package com.fooddelivery.restaurant.catalog;

import java.util.UUID;

/** A restaurant as the API returns it. */
record RestaurantResponse(UUID id, String name, String area, String cuisine) {
}
