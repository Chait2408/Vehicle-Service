package com.vehicleservice.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceTypeResponse(
        Long id,
        String name,
        String description,
        BigDecimal basePrice,
        BigDecimal estimatedHours,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
