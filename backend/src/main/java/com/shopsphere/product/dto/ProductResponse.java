package com.shopsphere.product.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shopsphere.product.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        @JsonProperty("_id") String id,
        String name,
        String description,
        BigDecimal price,
        String category,
        String image,
        Integer stock,
        Double rating,
        Integer numReviews,
        Instant createdAt
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId().toString(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getCategory(),
                p.getImage(),
                p.getStock(),
                p.getRating(),
                p.getNumReviews(),
                p.getCreatedAt()
        );
    }
}
