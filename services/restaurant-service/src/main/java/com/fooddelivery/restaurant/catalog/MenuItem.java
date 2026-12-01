package com.fooddelivery.restaurant.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** A dish on a restaurant's menu. Money is stored in the smallest unit (paise). */
@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "restaurant_id")
    private UUID restaurantId;

    private String name;

    @Column(name = "price_minor")
    private long priceMinor;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 3)
    private String currency;

    private boolean available;

    protected MenuItem() {
        // required by JPA
    }

    /** Creates an item that can be ordered straight away. */
    public MenuItem(UUID restaurantId, String name, long priceMinor, String currency) {
        this.restaurantId = restaurantId;
        this.name = name;
        this.priceMinor = priceMinor;
        this.currency = currency;
        this.available = true;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getPriceMinor() {
        return priceMinor;
    }

    public String getCurrency() {
        return currency;
    }

    public boolean isAvailable() {
        return available;
    }
}
