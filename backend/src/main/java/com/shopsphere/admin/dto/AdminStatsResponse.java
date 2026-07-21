package com.shopsphere.admin.dto;

import java.math.BigDecimal;

public record AdminStatsResponse(
        long totalUsers,
        long totalProducts,
        long totalOrders,
        BigDecimal revenue
) {
}
