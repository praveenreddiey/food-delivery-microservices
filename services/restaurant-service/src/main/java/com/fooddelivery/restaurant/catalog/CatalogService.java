package com.fooddelivery.restaurant.catalog;

import com.fooddelivery.restaurant.common.error.BusinessRuleViolationException;
import com.fooddelivery.restaurant.common.error.ConflictException;
import com.fooddelivery.restaurant.common.error.ResourceNotFoundException;
import com.fooddelivery.restaurant.common.error.RestaurantErrorCode;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business rules for restaurants and their menus. Owns the transaction boundaries. */
@Service
@Transactional(readOnly = true)
public class CatalogService {

    private static final String UNIQUE_ITEM_NAME_INDEX = "uq_menu_items_restaurant_name";
    // The id breaks ties so rows with equal names cannot move between pages.
    private static final Sort BY_NAME = Sort.by("name", "id");

    private final RestaurantRepository restaurants;
    private final MenuItemRepository menuItems;

    CatalogService(RestaurantRepository restaurants, MenuItemRepository menuItems) {
        this.restaurants = restaurants;
        this.menuItems = menuItems;
    }

    /** Registers a restaurant. Surrounding spaces are removed from every field. */
    @Transactional
    public Restaurant createRestaurant(String name, String area, String cuisine) {
        return restaurants.save(new Restaurant(name.strip(), area.strip(), cuisine.strip()));
    }

    /** Lists restaurants by name; a null or blank area means all areas. */
    public Page<Restaurant> listRestaurants(String area, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, BY_NAME);
        if (area == null || area.isBlank()) {
            return restaurants.findAll(pageable);
        }
        return restaurants.findByArea(area.strip(), pageable);
    }

    /** Returns one restaurant, or throws {@link ResourceNotFoundException}. */
    public Restaurant getRestaurant(UUID restaurantId) {
        return restaurants.findById(restaurantId).orElseThrow(() -> new ResourceNotFoundException(
                RestaurantErrorCode.RESTAURANT_NOT_FOUND,
                "No restaurant exists with id " + restaurantId));
    }

    /**
     * Adds a dish to a menu.
     *
     * @throws ResourceNotFoundException if the restaurant does not exist
     * @throws BusinessRuleViolationException if the price is not above zero
     * @throws ConflictException if the menu already has that name, ignoring case
     */
    @Transactional
    public MenuItem addMenuItem(UUID restaurantId, String name, long priceMinor, String currency) {
        getRestaurant(restaurantId);
        if (priceMinor <= 0) {
            throw new BusinessRuleViolationException(
                    RestaurantErrorCode.MENU_ITEM_PRICE_INVALID,
                    "Price must be above zero, but amountMinor was " + priceMinor);
        }
        return saveUniquelyNamed(new MenuItem(restaurantId, name.strip(), priceMinor, currency));
    }

    /** Lists a menu by item name. Throws if the restaurant does not exist. */
    public Page<MenuItem> listMenuItems(UUID restaurantId, int page, int pageSize) {
        getRestaurant(restaurantId);
        return menuItems.findByRestaurantId(restaurantId, PageRequest.of(page, pageSize, BY_NAME));
    }

    /** Sets (never toggles) availability, so repeating a request is harmless. */
    @Transactional
    public MenuItem setAvailability(UUID restaurantId, UUID menuItemId, boolean available) {
        getRestaurant(restaurantId);
        MenuItem item = menuItems.findByIdAndRestaurantId(menuItemId, restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        RestaurantErrorCode.MENU_ITEM_NOT_FOUND,
                        "Restaurant " + restaurantId + " has no menu item with id " + menuItemId));
        item.setAvailable(available);
        return item;
    }

    private MenuItem saveUniquelyNamed(MenuItem item) {
        try {
            // Flush now so a duplicate fails here, where it can be translated, not at commit.
            return menuItems.saveAndFlush(item);
        } catch (DataIntegrityViolationException exception) {
            if (!String.valueOf(exception.getMostSpecificCause().getMessage()).contains(UNIQUE_ITEM_NAME_INDEX)) {
                throw exception;
            }
            throw new ConflictException(
                    RestaurantErrorCode.MENU_ITEM_ALREADY_EXISTS,
                    "This menu already has an item named '" + item.getName() + "'");
        }
    }
}
