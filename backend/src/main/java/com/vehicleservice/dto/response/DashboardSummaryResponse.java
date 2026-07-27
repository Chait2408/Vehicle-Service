package com.vehicleservice.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardSummaryResponse(
        long totalCustomers,
        long totalVehicles,
        long todaysOrders,
        Map<String, Long> ordersByStatus,
        BigDecimal monthlyRevenue,
        List<ServiceOrderResponse> recentOrders
) {}
