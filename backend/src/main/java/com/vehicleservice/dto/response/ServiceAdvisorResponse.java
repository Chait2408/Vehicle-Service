package com.vehicleservice.dto.response;

import java.util.List;

/**
 * Response DTO returned by the AI Service Advisor endpoint.
 * Contains structured AI recommendations parsed from the Ollama response.
 */
public record ServiceAdvisorResponse(
        String vehicleSummary,
        String complaint,
        String recommendedChecks,
        String priority,
        String suggestedServices,
        String rawAdvice,
        boolean aiAvailable
) {}
