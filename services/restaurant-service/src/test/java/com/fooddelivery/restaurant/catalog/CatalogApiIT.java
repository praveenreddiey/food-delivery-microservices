package com.fooddelivery.restaurant.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Runs the whole service against a real PostgreSQL. Each AC-n refers to the feature 001 spec. */
@SpringBootTest(properties = "spring.datasource.password=replaced-by-testcontainers")
@AutoConfigureMockMvc
@Testcontainers
class CatalogApiIT {

    private static final String RESTAURANTS = "/v1/restaurants";

    @Container
    @ServiceConnection
    static PostgreSQLContainer database = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MenuItemRepository menuItems;

    @Autowired
    private RestaurantRepository restaurants;

    @BeforeEach
    void emptyTheDatabase() {
        menuItems.deleteAll();
        restaurants.deleteAll();
    }

    @Test
    void createsRestaurantWithLocationAndServerGeneratedId() throws Exception { // AC-1
        postJson(RESTAURANTS, restaurantJson("Paradise", "Secunderabad"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString(RESTAURANTS + "/")))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Paradise"));
    }

    @Test
    void returnsBadRequestListingEveryInvalidField() throws Exception { // AC-2
        postJson(RESTAURANTS, "{\"name\": \"   \", \"area\": \"Madhapur\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.traceId").isNotEmpty())
                .andExpect(jsonPath("$.errors[?(@.field == 'name')]").exists())
                .andExpect(jsonPath("$.errors[?(@.field == 'cuisine')]").exists());
    }

    @Test
    void returnsBadRequestWhenMenuItemHasNoPrice() throws Exception { // AC-2
        postJson(menuOf(createRestaurant("Paradise", "Secunderabad")), "{\"name\": \"Biryani\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'price')]").exists());
    }

    @Test
    void listsRestaurantsTwentyPerPageByDefault() throws Exception { // AC-3
        for (int number = 10; number < 31; number++) {
            createRestaurant("Restaurant " + number, "Madhapur");
        }

        mockMvc.perform(get(RESTAURANTS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(20))
                .andExpect(jsonPath("$.pageSize").value(20))
                .andExpect(jsonPath("$.totalItems").value(21));
        mockMvc.perform(get(RESTAURANTS).param("page", "1"))
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void returnsBadRequestWhenPageSizeIsAboveOneHundred() throws Exception { // AC-4
        mockMvc.perform(get(RESTAURANTS).param("pageSize", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("pageSize"));
    }

    @Test
    void listsOnlyRestaurantsInTheRequestedAreaIgnoringCase() throws Exception { // AC-5
        createRestaurant("Paradise", "Secunderabad");
        createRestaurant("Chutneys", "Madhapur");

        mockMvc.perform(get(RESTAURANTS).param("area", "madhapur"))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Chutneys"));
    }

    @Test
    void returnsNotFoundForUnknownRestaurantAndItsMenu() throws Exception { // AC-6
        String unknown = RESTAURANTS + "/" + UUID.randomUUID();

        mockMvc.perform(get(unknown))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESTAURANT_NOT_FOUND"))
                .andExpect(jsonPath("$.instance").value(unknown));
        mockMvc.perform(get(unknown + "/menu-items"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESTAURANT_NOT_FOUND"));
    }

    @Test
    void addsMenuItemThatIsAvailable() throws Exception { // AC-7
        postJson(menuOf(createRestaurant("Paradise", "Secunderabad")), menuItemJson("Biryani", 35000))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.price.amountMinor").value(35000))
                .andExpect(jsonPath("$.price.currency").value("INR"));
    }

    @Test
    void returnsUnprocessableWhenPriceIsZero() throws Exception { // AC-8
        postJson(menuOf(createRestaurant("Paradise", "Secunderabad")), menuItemJson("Biryani", 0))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("MENU_ITEM_PRICE_INVALID"));
    }

    @Test
    void returnsConflictWhenItemNameRepeatsIgnoringCase() throws Exception { // AC-9
        String menu = menuOf(createRestaurant("Paradise", "Secunderabad"));
        postJson(menu, menuItemJson("Biryani", 35000)).andExpect(status().isCreated());

        postJson(menu, menuItemJson("BIRYANI", 40000))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MENU_ITEM_ALREADY_EXISTS"));
    }

    @Test
    void keepsTheSameResultWhenAvailabilityIsSetTwice() throws Exception { // AC-10
        String menu = menuOf(createRestaurant("Paradise", "Secunderabad"));
        String location = postJson(menu, menuItemJson("Biryani", 35000))
                .andReturn().getResponse().getHeader("Location");
        assertThat(location).isNotNull();

        for (int attempt = 0; attempt < 2; attempt++) {
            putJson(location + "/availability", "{\"available\": false}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.available").value(false));
        }
        mockMvc.perform(get(menu))
                .andExpect(jsonPath("$.items[0].available").value(false));
    }

    @Test
    void returnsNotFoundForMenuItemOfAnotherRestaurant() throws Exception { // AC-11
        String otherRestaurantItem = postJson(menuOf(createRestaurant("Chutneys", "Madhapur")),
                menuItemJson("Idli", 9000)).andReturn().getResponse().getHeader("Location");
        String itemId = otherRestaurantItem.substring(otherRestaurantItem.lastIndexOf('/') + 1);
        String menu = menuOf(createRestaurant("Paradise", "Secunderabad"));

        putJson(menu + "/" + itemId + "/availability", "{\"available\": false}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("MENU_ITEM_NOT_FOUND"));
    }

    private String createRestaurant(String name, String area) throws Exception {
        return postJson(RESTAURANTS, restaurantJson(name, area))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private static String menuOf(String restaurantPath) {
        return restaurantPath + "/menu-items";
    }

    private ResultActions postJson(String path, String json) throws Exception {
        return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions putJson(String path, String json) throws Exception {
        return mockMvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String restaurantJson(String name, String area) {
        return """
                {"name": "%s", "area": "%s", "cuisine": "Hyderabadi"}""".formatted(name, area);
    }

    private static String menuItemJson(String name, long amountMinor) {
        return """
                {"name": "%s", "price": {"amountMinor": %d, "currency": "INR"}}""".formatted(name, amountMinor);
    }
}
