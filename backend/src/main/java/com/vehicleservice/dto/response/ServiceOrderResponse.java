package com.vehicleservice.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ServiceOrderResponse(
        Long id,
        Long vehicleId,
        String vehicleSummary,
        String customerName,
        String status,
        LocalDate orderDate,
        BigDecimal totalAmount,
        String notes,
        List<ServiceItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
