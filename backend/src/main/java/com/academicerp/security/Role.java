package com.academicerp.security;

/** The two roles required by the deliverables. Spring authorities are "ROLE_" + name(). */
public enum Role {
    ADMIN, USER;

    public String authority() {
        return "ROLE_" + name();
    }
}
