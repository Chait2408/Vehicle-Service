package com.vehicleservice.dto.response;

import java.time.LocalDateTime;

public record VehicleResponse(
        Long id,
        Long customerId,
        String customerName,
        String make,
        String model,
        int year,
        String licencePlate,
        String color,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
