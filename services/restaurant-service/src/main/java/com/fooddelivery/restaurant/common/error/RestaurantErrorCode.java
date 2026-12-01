package com.fooddelivery.restaurant.common.error;

/** Every error code this service can return. Clients branch on these, so never rename one. */
public enum RestaurantErrorCode {
    RESTAURANT_NOT_FOUND("Restaurant not found"),
    MENU_ITEM_NOT_FOUND("Menu item not found"),
    MENU_ITEM_ALREADY_EXISTS("Menu item already exists"),
    MENU_ITEM_PRICE_INVALID("Menu item price is invalid"),
    VALIDATION_FAILED("Request validation failed"),
    MALFORMED_REQUEST("Request could not be read"),
    REQUEST_REJECTED("Request was rejected"),
    INTERNAL_ERROR("Internal error");

    private final String title;

    RestaurantErrorCode(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
