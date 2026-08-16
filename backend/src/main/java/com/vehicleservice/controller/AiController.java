package com.vehicleservice.controller;

import com.vehicleservice.dto.request.ServiceAdvisorRequest;
import com.vehicleservice.dto.response.ServiceAdvisorResponse;
import com.vehicleservice.service.AiServiceAdvisorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for the AI Service Advisor feature.
 *
 * API:  POST /api/ai/service-advisor
 * Input:  { "vehicleId": 1, "complaint": "Brakes are making a squeaking noise" }
 * Output: { "vehicleSummary": "...", "rawAdvice": "...", "aiAvailable": true }
 *
 * The frontend sends ONLY the vehicleId and the complaint.
 * All data enrichment (vehicle details, service history) happens in the backend.
 */
@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiServiceAdvisorService advisorService;

    @PostMapping("/service-advisor")
    public ServiceAdvisorResponse getRecommendations(@Valid @RequestBody ServiceAdvisorRequest request) {
        log.info("[AiController] Received POST /api/ai/service-advisor for vehicleId={}", request.vehicleId());
        ServiceAdvisorResponse response = advisorService.getRecommendations(request);
        log.info("[AiController] Returning response for vehicleId={}, aiAvailable={}", request.vehicleId(), response.aiAvailable());
        return response;
    }
}
