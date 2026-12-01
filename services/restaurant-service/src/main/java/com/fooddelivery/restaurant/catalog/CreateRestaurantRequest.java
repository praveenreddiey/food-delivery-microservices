package com.fooddelivery.restaurant.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of "register a restaurant". Limits match the database columns and the API contract. */
record CreateRestaurantRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 100) String area,
        @NotBlank @Size(max = 60) String cuisine) {
}
