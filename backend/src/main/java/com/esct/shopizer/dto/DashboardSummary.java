package com.esct.shopizer.dto;

import java.math.BigDecimal;

public record DashboardSummary(
        long totalStores,
        long activeStores,
        long totalCategories,
        long totalProducts,
        long lowStockProducts,
        long totalCustomers,
        long totalOrders,
        long pendingOrders,
        BigDecimal totalRevenue
) {
}
