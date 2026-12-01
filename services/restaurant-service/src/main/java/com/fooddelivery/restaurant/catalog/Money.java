package com.fooddelivery.restaurant.catalog;

import jakarta.validation.constraints.NotNull;

/**
 * An amount in the smallest unit (paise). There is deliberately no minimum here:
 * a price of zero is a business rule answered with 422, not a validation 400.
 */
record Money(@NotNull Long amountMinor, @NotNull Currency currency) {

    enum Currency {
        INR
    }
}
