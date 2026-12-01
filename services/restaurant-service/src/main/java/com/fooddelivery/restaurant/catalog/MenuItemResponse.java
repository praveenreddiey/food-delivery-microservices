package com.fooddelivery.restaurant.catalog;

import java.util.UUID;

/** A menu item as the API returns it. */
record MenuItemResponse(UUID id, String name, Money price, boolean available) {
}
