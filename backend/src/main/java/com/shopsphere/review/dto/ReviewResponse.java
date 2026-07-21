package com.shopsphere.review.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shopsphere.review.Review;

import java.time.Instant;

public record ReviewResponse(
        @JsonProperty("_id") String id,
        UserBrief user,
        String product,
        Integer rating,
        String comment,
        Instant createdAt
) {
    public record UserBrief(
            @JsonProperty("_id") String id,
            String name
    ) {
    }

    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId().toString(),
                new UserBrief(review.getUser().getId().toString(), review.getUser().getName()),
                review.getProduct().getId().toString(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
