package com.vehicleservice.dto.response;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String address,
        int vehicleCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
