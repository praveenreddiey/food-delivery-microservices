CREATE TABLE restaurants (
    id         uuid         PRIMARY KEY,
    name       varchar(150) NOT NULL,
    area       varchar(100) NOT NULL,
    cuisine    varchar(60)  NOT NULL,
    created_at timestamptz  NOT NULL DEFAULT now()
);

CREATE INDEX ix_restaurants_area ON restaurants (lower(area));

CREATE TABLE menu_items (
    id            uuid         PRIMARY KEY,
    restaurant_id uuid         NOT NULL REFERENCES restaurants (id),
    name          varchar(150) NOT NULL,
    price_minor   bigint       NOT NULL CHECK (price_minor > 0),
    currency      char(3)      NOT NULL,
    available     boolean      NOT NULL,
    created_at    timestamptz  NOT NULL DEFAULT now()
);

-- Enforced here, not only in Java: two concurrent requests could both pass a "does it exist?" check.
CREATE UNIQUE INDEX uq_menu_items_restaurant_name ON menu_items (restaurant_id, lower(name));
