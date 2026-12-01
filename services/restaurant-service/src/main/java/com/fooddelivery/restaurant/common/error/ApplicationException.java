package com.fooddelivery.restaurant.common.error;

import org.springframework.http.HttpStatus;

/** Base of every expected failure. See docs/error-handling.md. */
public abstract class ApplicationException extends RuntimeException {

    private final RestaurantErrorCode errorCode;
    private final HttpStatus httpStatus;

    protected ApplicationException(RestaurantErrorCode errorCode, HttpStatus httpStatus, String detail) {
        super(detail);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public RestaurantErrorCode errorCode() {
        return errorCode;
    }

    public HttpStatus httpStatus() {
        return httpStatus;
    }
}
