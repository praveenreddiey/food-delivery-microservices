package com.fooddelivery.restaurant.common.error;

import org.springframework.http.HttpStatus;

/** 409: the request clashes with current state. */
public class ConflictException extends ApplicationException {

    public ConflictException(RestaurantErrorCode errorCode, String detail) {
        super(errorCode, HttpStatus.CONFLICT, detail);
    }
}
