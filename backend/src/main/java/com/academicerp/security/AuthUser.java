package com.academicerp.security;

/** The logged-in user, rebuilt from the JWT on every request (no server session). */
public record AuthUser(String email, String name, Role role) {
}
