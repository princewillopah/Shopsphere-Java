package com.shopsphere.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderRequest(
        @NotEmpty(message = "No items in cart")
        @Valid
        List<OrderItemRequest> items,

        BigDecimal totalAmount,

        @NotBlank(message = "Shipping address is required")
        String shippingAddress,

        @NotBlank(message = "Payment method is required")
        String paymentMethod
) {
}
