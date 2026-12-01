package com.fooddelivery.restaurant.common.error;

import org.springframework.http.HttpStatus;

/** 404: the thing asked for does not exist. */
public class ResourceNotFoundException extends ApplicationException {

    public ResourceNotFoundException(RestaurantErrorCode errorCode, String detail) {
        super(errorCode, HttpStatus.NOT_FOUND, detail);
    }
}
