package com.academicerp.exception;

/** A requested resource (e.g. a course id in the URL) does not exist. Mapped to 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
