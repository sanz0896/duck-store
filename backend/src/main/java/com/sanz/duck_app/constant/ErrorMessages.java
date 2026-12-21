
package com.sanz.duck_app.constant;

public final class ErrorMessages {

    private ErrorMessages() {}

    public static final String INVALID_REQUEST = "Invalid request body or field value";
    public static final String RESOURCE_NOT_FOUND = "Requested resource not found";
    public static final String DATA_CONFLICT ="This duck already exists with the selected color, size, and price. Please choose a different price.";
    public static final String UNEXPECTED_ERROR = "An unexpected error occurred";
}
