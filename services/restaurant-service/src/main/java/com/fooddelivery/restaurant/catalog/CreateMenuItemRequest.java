package com.fooddelivery.restaurant.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of "add a menu item". {@code @Valid} makes the nested price be checked too. */
record CreateMenuItemRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull @Valid Money price) {
}
