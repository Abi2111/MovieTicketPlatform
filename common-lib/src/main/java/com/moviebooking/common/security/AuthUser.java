package com.moviebooking.common.security;

import java.util.List;

/** Authenticated principal built from the JWT. */
public record AuthUser(Long id, String email, String name, List<String> roles) {
    public boolean isAdmin() { return roles != null && roles.contains("ROLE_ADMIN"); }
}
