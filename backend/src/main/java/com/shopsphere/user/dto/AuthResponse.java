package com.shopsphere.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Returned by signup/login. Carries the JWT the client must send back as
 * {@code Authorization: Bearer <token>}.
 */
public record AuthResponse(
        @JsonProperty("_id") String id,
        String name,
        String email,
        @JsonProperty("isAdmin") boolean isAdmin,
        String token
) {
}
