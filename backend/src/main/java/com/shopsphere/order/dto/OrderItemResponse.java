package com.shopsphere.order.dto;

import com.shopsphere.product.dto.ProductResponse;

import java.math.BigDecimal;

public record OrderItemResponse(
        ProductResponse product,
        Integer quantity,
        BigDecimal price
) {
}
