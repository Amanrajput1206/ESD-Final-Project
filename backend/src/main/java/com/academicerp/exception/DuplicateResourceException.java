package com.academicerp.exception;

/** A unique business key already exists (e.g. course code). Mapped to 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
