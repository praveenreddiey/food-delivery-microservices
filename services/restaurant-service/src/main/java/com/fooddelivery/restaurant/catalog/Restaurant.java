package com.fooddelivery.restaurant.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** A restaurant row. */
@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;
    private String area;
    private String cuisine;

    protected Restaurant() {
        // required by JPA
    }

    public Restaurant(String name, String area, String cuisine) {
        this.name = name;
        this.area = area;
        this.cuisine = cuisine;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getArea() {
        return area;
    }

    public String getCuisine() {
        return cuisine;
    }
}
