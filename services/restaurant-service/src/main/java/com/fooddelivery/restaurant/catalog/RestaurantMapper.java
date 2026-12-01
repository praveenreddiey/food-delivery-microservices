package com.fooddelivery.restaurant.catalog;

/** Converts entities to response records, so entities never reach the API. */
final class RestaurantMapper {

    private RestaurantMapper() {
    }

    static RestaurantResponse toResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(), restaurant.getName(), restaurant.getArea(), restaurant.getCuisine());
    }

    static MenuItemResponse toResponse(MenuItem item) {
        Money price = new Money(item.getPriceMinor(), Money.Currency.valueOf(item.getCurrency()));
        return new MenuItemResponse(item.getId(), item.getName(), price, item.isAvailable());
    }
}
