# Plan for feature 001: Restaurant catalog

- **Status:** Approved
- **Spec:** [spec.md](spec.md)
- **Contract:** [contracts/restaurant-service/openapi.yaml](../../contracts/restaurant-service/openapi.yaml)
  (`createRestaurant`, `listRestaurants`, `getRestaurant`, `createMenuItem`, `listMenuItems`, `setMenuItemAvailability`)

## Decision needed: Spring Boot version

`docs/conventions.md` says 3.x, which is out of date: start.spring.io now offers
only 4.x (checked 2026-11-29). Approving this plan changes the conventions to 4.1.x.

| Option | Gains | Costs |
|---|---|---|
| **4.1.3** with Spring Cloud 2025.1.5 (proposed) | Current, and several patch releases old | Not the newest |
| 4.2.0 with Spring Cloud 2026.0.0 | Newest features | A first release: more likely to hit bugs and libraries not yet caught up |
| 3.x | Most tutorials; still common in existing company code | Cannot be generated from start.spring.io; learning an older line |

## Change after approval (2026-11-30)

Code generation was dropped in favour of hand-written controllers ([decision 0005](../../docs/decisions/0005-hand-written-controllers.md)).
Steps 1, 2 and 5 below, the generator dependency and the two generator risks no longer apply.

## Approach

A new Maven project in `services/restaurant-service/`, laid out as in
`docs/conventions.md`.

1. `openapi-generator-maven-plugin` 7.28.0 generates `CatalogApi` and the DTOs
   from the contract into `target/generated-sources`.
2. `catalog/CatalogController` implements `CatalogApi`.
3. `catalog/CatalogService` holds business rules and transactions.
4. `catalog/RestaurantRepository` and `catalog/MenuItemRepository` (Spring Data JPA)
   over the `Restaurant` and `MenuItem` entities.
5. `catalog/RestaurantMapper`: handwritten entity-to-DTO mapping.
6. `common/error`: the exception classes, `RestaurantErrorCode` and the global handler.
7. `common/logging`: a filter that puts a `traceId` in the logging context
   (accepted from the request header, otherwise generated).

`infra/docker-compose.yml` provides PostgreSQL. The root `pom.xml` aggregator is added.
A service `Dockerfile` waits until phase 3, when we first run several copies.

## Data model

`V1__create_restaurants_and_menu_items.sql`:

- `restaurants(id uuid pk, name, area, cuisine, created_at)`, index on `lower(area)`
- `menu_items(id uuid pk, restaurant_id fk, name, price_minor bigint check > 0, currency, available boolean, created_at)`
- **Unique index on `(restaurant_id, lower(name))`** for AC-9. The database enforces
  it, because "check, then insert" lets two concurrent requests both pass.

## Interactions with other services

None.

## New dependencies

Versions come from the Spring Boot BOM unless stated.

| Dependency | Why |
|---|---|
| `spring-boot-starter-webmvc` | REST endpoints |
| `spring-boot-starter-validation` | Enforces the contract's constraints (AC-2, AC-4) |
| `spring-boot-starter-data-jpa`, `postgresql` | Persistence |
| `spring-boot-starter-flyway`, `flyway-database-postgresql` | Versioned schema changes |
| `openapi-generator-maven-plugin` 7.28.0 (build only) | Contract-first code generation |
| `spring-boot-starter-webmvc-test`, `spring-boot-testcontainers`, `testcontainers-postgresql`, `testcontainers-junit-jupiter` (test only) | Tests against real PostgreSQL |

## Config

| Key | Env var | Local default |
|---|---|---|
| `server.port` | `SERVER_PORT` | 8082 |
| `spring.datasource.url` | `RESTAURANT_DB_URL` | `jdbc:postgresql://localhost:5432/restaurant` |
| `spring.datasource.username` | `RESTAURANT_DB_USERNAME` | `restaurant` |
| `spring.datasource.password` | `RESTAURANT_DB_PASSWORD` | none (secret) |

## Risks and trade-offs

- **OpenAPI 3.1 support in the generator** is less mature than 3.0. If generation
  fails, fall back to 3.0.3 and update `docs/conventions.md`.
- **Generator and Spring Boot 4 compatibility** is unverified until the first build.
- **Offset pagination:** simple, but slow on deep pages. Fine at this size.
- **No authentication yet:** run locally only until phase 2.
- **Handwritten mapper over MapStruct:** less magic and no extra dependency; more
  typing if entities multiply.
