package com.shopsphere.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shopsphere.user.User;

import java.time.Instant;

public record UserResponse(
        @JsonProperty("_id") String id,
        String name,
        String email,
        @JsonProperty("isAdmin") boolean isAdmin,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId().toString(),
                user.getName(),
                user.getEmail(),
                user.isAdmin(),
                user.getCreatedAt()
        );
    }
}
