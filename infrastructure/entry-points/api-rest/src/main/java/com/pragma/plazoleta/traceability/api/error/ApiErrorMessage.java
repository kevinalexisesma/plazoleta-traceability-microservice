package com.pragma.plazoleta.traceability.api.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ApiErrorMessage {

    INVALID_ORDER_ID("The order id must be a number"),
    INVALID_RESTAURANT_ID("The restaurant id must be a number"),
    AUTHENTICATION_REQUIRED("A valid access token is required"),
    ACCESS_DENIED("Your role is not allowed to perform this action"),
    UNEXPECTED_ERROR("An unexpected error occurred");

    private final String message;
}
