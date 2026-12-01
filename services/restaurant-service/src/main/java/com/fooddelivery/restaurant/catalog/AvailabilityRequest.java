package com.fooddelivery.restaurant.catalog;

import jakarta.validation.constraints.NotNull;

/** Body of "set availability". A {@code Boolean} so that a missing value is rejected, not read as false. */
record AvailabilityRequest(@NotNull Boolean available) {
}
