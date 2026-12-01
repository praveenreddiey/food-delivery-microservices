# Feature 001: Restaurant catalog

- **Status:** Implemented
- **Service(s):** `restaurant-service`
- **Roadmap phase:** 1

## Why

Customers need to browse restaurants and menus before they can order. This is the
first service, so it also establishes REST design, validation, the error format,
contract-first API design and database migrations.

## User stories

- As a restaurant owner, I want to register my restaurant and its menu, so that customers can find it.
- As a customer, I want to browse restaurants and their menus, so that I can choose what to order.
- As a restaurant owner, I want to mark an item unavailable, so that nobody orders it.

## Acceptance criteria

- **AC-1:** Given a valid name, area and cuisine, when a restaurant is created, then the response is `201` with a `Location` header and a server-generated id.
- **AC-2:** Given a missing or blank required field, when a restaurant or menu item is created, then the response is `400` and lists each invalid field.
- **AC-3:** Given existing restaurants, when they are listed, then the response is paginated, 20 per page by default.
- **AC-4:** Given a `pageSize` above 100, when restaurants are listed, then the response is `400`.
- **AC-5:** Given an area filter, when restaurants are listed, then only restaurants in that area are returned.
- **AC-6:** Given an unknown restaurant id, when it or its menu is requested, then the response is `404` with code `RESTAURANT_NOT_FOUND`.
- **AC-7:** Given a restaurant, when a menu item with a name and a price is added, then the response is `201` and the item is available.
- **AC-8:** Given a price of zero or less, when a menu item is added, then the response is `422` with code `MENU_ITEM_PRICE_INVALID`.
- **AC-9:** Given a restaurant that already has an item with the same name (ignoring case), when it is added again, then the response is `409` with code `MENU_ITEM_ALREADY_EXISTS`.
- **AC-10:** Given a menu item, when its availability is changed, then the menu shows the new value, and repeating the same request gives the same result.
- **AC-11:** Given a menu item id that does not belong to the restaurant, when its availability is changed, then the response is `404` with code `MENU_ITEM_NOT_FOUND`.

## Out of scope

- Authentication and ownership checks (phase 2): until then anyone can call any endpoint, so run locally only.
- Stock quantities and reservation (phase 4).
- Caching and running several copies (phase 3).
- Deleting restaurants or menu items, images, ratings, search by text.

## Decisions

- Availability is a simple yes/no. Stock counts arrive in phase 4.
- Area is free text, matched ignoring case.
- A restaurant has one cuisine.
