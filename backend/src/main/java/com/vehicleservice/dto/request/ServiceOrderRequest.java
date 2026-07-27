package com.vehicleservice.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record ServiceOrderRequest(
        @NotNull Long vehicleId,
        @NotNull LocalDate orderDate,
        @Size(max = 1000) String notes,
        @NotNull @Size(min = 1) @Valid List<ServiceItemRequest> items
) {}
