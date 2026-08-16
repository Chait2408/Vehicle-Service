package com.vehicleservice.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for the AI Service Advisor.
 * The frontend only needs to provide the vehicle ID and the customer complaint.
 * The backend fetches all history and builds the AI prompt itself.
 */
public record ServiceAdvisorRequest(
        @NotNull Long vehicleId,
        @NotNull @Size(min = 5, max = 1000) String complaint
) {}
