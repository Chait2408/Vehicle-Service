package com.vehicleservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vehicleservice.dto.request.ServiceAdvisorRequest;
import com.vehicleservice.dto.response.ServiceAdvisorResponse;
import com.vehicleservice.entity.ServiceItem;
import com.vehicleservice.entity.ServiceOrder;
import com.vehicleservice.entity.Vehicle;
import com.vehicleservice.exception.ResourceNotFoundException;
import com.vehicleservice.repository.ServiceOrderRepository;
import com.vehicleservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service that integrates with a local Ollama instance to provide
 * AI-powered vehicle service recommendations.
 *
 * Architecture: Angular → Spring Boot → Ollama (localhost) → Spring Boot → Angular
 * No external AI API is used. The model runs fully locally.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiServiceAdvisorService {

    private final VehicleRepository vehicleRepository;
    private final ServiceOrderRepository serviceOrderRepository;
    private final ObjectMapper objectMapper;

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.model:llama3.2}")
    private String ollamaModel;

    @Value("${ollama.timeout-seconds:60}")
    private int timeoutSeconds;

    /**
     * Main entry point. Fetches vehicle + service history from DB,
     * builds a structured prompt, calls Ollama, and returns parsed advice.
     */
    public ServiceAdvisorResponse getRecommendations(ServiceAdvisorRequest request) {
        log.info("[AI Advisor] Step 1: Retrieving vehicle id={}", request.vehicleId());
        // 1. Fetch vehicle from DB
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", request.vehicleId()));

        String vehicleSummary = vehicle.getYear() + " " + vehicle.getMake() + " " + vehicle.getModel()
                + " (" + vehicle.getLicencePlate() + ")";
        log.info("[AI Advisor] Step 1 Complete: Vehicle = {}", vehicleSummary);

        // 2. Fetch service history for this vehicle
        log.info("[AI Advisor] Step 2: Fetching service history for vehicle id={}", request.vehicleId());
        List<ServiceOrder> history = serviceOrderRepository.findByVehicleId(request.vehicleId());
        log.info("[AI Advisor] Step 2 Complete: Found {} previous orders", history.size());

        // 3. Build the AI prompt
        log.info("[AI Advisor] Step 3: Building prompt with complaint: '{}'", request.complaint());
        String prompt = buildPrompt(vehicleSummary, history, request.complaint());

        // 4. Call Ollama & process response
        try {
            log.info("[AI Advisor] Step 4: Calling Ollama endpoint {} with model '{}'", ollamaBaseUrl, ollamaModel);
            String rawResponse = callOllama(prompt);
            log.info("Ollama response received for vehicle {}", request.vehicleId());

            log.info("[AI Advisor] Step 5: Parsing Ollama response (length: {} chars)", rawResponse.length());
            String recommendedChecks = extractSection(rawResponse, "Recommended Checks", "Priority");
            String priority = extractPriority(rawResponse);
            String suggestedServices = extractSection(rawResponse, "Suggested Services", "Important");

            log.info("[AI Advisor] Step 6: Building ServiceAdvisorResponse DTO [priority={}, checksFound={}, servicesFound={}]",
                    priority, recommendedChecks != null, suggestedServices != null);

            ServiceAdvisorResponse responseDto = new ServiceAdvisorResponse(
                    vehicleSummary,
                    request.complaint(),
                    recommendedChecks,
                    priority,
                    suggestedServices,
                    rawResponse,
                    true
            );

            log.info("[AI Advisor] Step 7: Successfully returning ServiceAdvisorResponse for vehicle {}", request.vehicleId());
            return responseDto;

        } catch (Exception e) {
            log.error("[AI Advisor] Exception occurred during AI advisor processing for vehicle {}: {}",
                    request.vehicleId(), e.getMessage(), e);

            return new ServiceAdvisorResponse(
                    vehicleSummary,
                    request.complaint(),
                    null,
                    null,
                    null,
                    "AI Service Advisor is currently unavailable. Please make sure Ollama is running locally (ollama serve) and the model '" + ollamaModel + "' is pulled (ollama pull " + ollamaModel + ").",
                    false
            );
        }
    }

    /**
     * Builds a structured, context-rich prompt for the LLM.
     * The backend enriches the prompt with vehicle data and history — Angular only sends vehicleId + complaint.
     */
    private String buildPrompt(String vehicleSummary, List<ServiceOrder> history, String complaint) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an expert vehicle service advisor at a professional auto service centre. ");
        sb.append("Analyze the following vehicle information and provide practical service recommendations.\n\n");

        sb.append("## Vehicle\n");
        sb.append(vehicleSummary).append("\n\n");

        sb.append("## Customer Complaint\n");
        sb.append(complaint).append("\n\n");

        sb.append("## Previous Service History\n");
        if (history.isEmpty()) {
            sb.append("No previous service history on record.\n\n");
        } else {
            for (ServiceOrder order : history) {
                sb.append("- Date: ").append(order.getOrderDate())
                        .append(", Status: ").append(order.getStatus().name()).append("\n");
                if (order.getItems() != null) {
                    for (ServiceItem item : order.getItems()) {
                        sb.append("  • ").append(item.getServiceType().getName()).append("\n");
                    }
                }
            }
            sb.append("\n");
        }

        sb.append("## Instructions\n");
        sb.append("Based on the complaint and service history, provide a concise recommendation in this exact format:\n\n");
        sb.append("**Recommended Checks:**\n");
        sb.append("• [check 1]\n• [check 2]\n\n");
        sb.append("**Priority:** HIGH / MEDIUM / LOW\n\n");
        sb.append("**Suggested Services:**\n");
        sb.append("• [service name from the shop's known list]\n\n");
        sb.append("**Important:** This is an AI-assisted recommendation, not a definitive diagnosis. ");
        sb.append("A certified mechanic should perform the actual inspection.\n\n");
        sb.append("Keep the response concise (under 250 words). Do not include disclaimers beyond the one above.");

        return sb.toString();
    }

    /**
     * Calls the Ollama /api/generate endpoint using Java's built-in HttpClient.
     * Uses stream=false so Ollama returns a single complete JSON response object.
     */
    private String callOllama(String prompt) throws Exception {
        String requestBody = objectMapper.writeValueAsString(
                new OllamaRequest(ollamaModel, prompt, false)
        );

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(ollamaBaseUrl + "/api/generate"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        log.debug("[AI Advisor] Sending HTTP POST to {}", httpRequest.uri());
        HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        log.debug("[AI Advisor] Ollama HTTP status: {}", response.statusCode());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Ollama returned HTTP " + response.statusCode() + ": " + response.body());
        }

        JsonNode json = objectMapper.readTree(response.body());
        JsonNode responseNode = json.get("response");
        if (responseNode == null || responseNode.isNull()) {
            throw new RuntimeException("Missing 'response' field in Ollama JSON: " + response.body());
        }

        return responseNode.asText();
    }

    /**
     * Extracts a labeled section from the natural-language response.
     */
    private String extractSection(String text, String startHeader, String nextHeader) {
        if (text == null) return null;
        try {
            Pattern pattern = Pattern.compile("(?i)\\*?\\*?" + Pattern.quote(startHeader) + ":?\\*?\\*?\\s*(.*?)(?=\\n\\s*\\*?\\*?" + Pattern.quote(nextHeader) + "|$)", Pattern.DOTALL);
            Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                return matcher.group(1).trim();
            }
        } catch (Exception e) {
            log.debug("Section extraction skipped for {}: {}", startHeader, e.getMessage());
        }
        return null;
    }

    /**
     * Extracts priority (HIGH / MEDIUM / LOW) from the response text.
     */
    private String extractPriority(String text) {
        if (text == null) return null;
        try {
            Pattern pattern = Pattern.compile("(?i)\\*?\\*?Priority:?\\*?\\*?\\s*(HIGH|MEDIUM|LOW)", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                return matcher.group(1).toUpperCase();
            }
        } catch (Exception e) {
            log.debug("Priority extraction skipped: {}", e.getMessage());
        }
        return null;
    }

    /** Internal record for the Ollama API request body. */
    private record OllamaRequest(String model, String prompt, boolean stream) {}
}
