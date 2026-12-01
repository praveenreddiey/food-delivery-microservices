package com.fooddelivery.restaurant.common.error;

import org.springframework.http.HttpStatus;

/** 422: valid input that breaks a business rule. */
public class BusinessRuleViolationException extends ApplicationException {

    public BusinessRuleViolationException(RestaurantErrorCode errorCode, String detail) {
        super(errorCode, HttpStatus.UNPROCESSABLE_CONTENT, detail);
    }
}
