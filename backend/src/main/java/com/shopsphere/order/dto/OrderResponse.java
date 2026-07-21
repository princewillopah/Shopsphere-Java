package com.shopsphere.order.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        @JsonProperty("_id") String id,
        String user,
        List<OrderItemResponse> items,
        BigDecimal totalAmount,
        String status,
        String shippingAddress,
        String paymentMethod,
        Instant createdAt
) {
}
