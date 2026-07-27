package com.vehicleservice.dto.response;

import java.math.BigDecimal;

public record ServiceItemResponse(
        Long id,
        String serviceTypeName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal,
        String notes
) {}
