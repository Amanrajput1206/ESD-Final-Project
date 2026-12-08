package com.academicerp.exception;

/**
 * The request is well-formed but breaks a business rule that needs the database to check
 * (e.g. unknown specialisation, clashing slots). Mapped to 400. The optional field name lets
 * the frontend show the message next to the right input.
 */
public class BusinessValidationException extends RuntimeException {

    private final String field;

    public BusinessValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
