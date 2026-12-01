package com.fooddelivery.restaurant.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Translates HTTP calls into {@link CatalogService} calls. The paths and shapes must match
 * contracts/restaurant-service/openapi.yaml.
 */
@RestController
@RequestMapping(CatalogController.RESTAURANTS)
class CatalogController {

    static final String RESTAURANTS = "/v1/restaurants";
    private static final String RESTAURANT = "/{restaurantId}";
    private static final String MENU_ITEMS = RESTAURANT + "/menu-items";
    private static final String MENU_ITEM = MENU_ITEMS + "/{menuItemId}";
    private static final String DEFAULT_PAGE = "0";
    private static final String DEFAULT_PAGE_SIZE = "20";
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_AREA_LENGTH = 100;

    private final CatalogService catalog;

    CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @PostMapping
    ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        Restaurant created = catalog.createRestaurant(request.name(), request.area(), request.cuisine());
        return ResponseEntity.created(locationOf(RESTAURANT, created.getId()))
                .body(RestaurantMapper.toResponse(created));
    }

    @GetMapping
    PageResponse<RestaurantResponse> listRestaurants(
            @RequestParam(required = false) @Size(max = MAX_AREA_LENGTH) String area,
            @RequestParam(defaultValue = DEFAULT_PAGE) @Min(0) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) @Min(1) @Max(MAX_PAGE_SIZE) int pageSize) {
        return PageResponse.from(catalog.listRestaurants(area, page, pageSize), RestaurantMapper::toResponse);
    }

    @GetMapping(RESTAURANT)
    RestaurantResponse getRestaurant(@PathVariable UUID restaurantId) {
        return RestaurantMapper.toResponse(catalog.getRestaurant(restaurantId));
    }

    @PostMapping(MENU_ITEMS)
    ResponseEntity<MenuItemResponse> createMenuItem(
            @PathVariable UUID restaurantId, @Valid @RequestBody CreateMenuItemRequest request) {
        MenuItem created = catalog.addMenuItem(restaurantId, request.name(),
                request.price().amountMinor(), request.price().currency().name());
        return ResponseEntity.created(locationOf(MENU_ITEM, restaurantId, created.getId()))
                .body(RestaurantMapper.toResponse(created));
    }

    @GetMapping(MENU_ITEMS)
    PageResponse<MenuItemResponse> listMenuItems(
            @PathVariable UUID restaurantId,
            @RequestParam(defaultValue = DEFAULT_PAGE) @Min(0) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) @Min(1) @Max(MAX_PAGE_SIZE) int pageSize) {
        return PageResponse.from(
                catalog.listMenuItems(restaurantId, page, pageSize), RestaurantMapper::toResponse);
    }

    @PutMapping(MENU_ITEM + "/availability")
    MenuItemResponse setMenuItemAvailability(
            @PathVariable UUID restaurantId,
            @PathVariable UUID menuItemId,
            @Valid @RequestBody AvailabilityRequest request) {
        return RestaurantMapper.toResponse(
                catalog.setAvailability(restaurantId, menuItemId, request.available()));
    }

    private static URI locationOf(String path, Object... ids) {
        return UriComponentsBuilder.fromPath(RESTAURANTS + path).build(ids);
    }
}
