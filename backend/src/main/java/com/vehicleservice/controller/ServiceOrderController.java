package com.vehicleservice.controller;

import com.vehicleservice.dto.request.ServiceOrderRequest;
import com.vehicleservice.dto.request.StatusUpdateRequest;
import com.vehicleservice.dto.response.ServiceOrderResponse;
import com.vehicleservice.service.ServiceOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/service-orders")
@RequiredArgsConstructor
public class ServiceOrderController {

    private final ServiceOrderService serviceOrderService;

    @GetMapping
    public Page<ServiceOrderResponse> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return serviceOrderService.findAll(PageRequest.of(page, size), status);
    }

    @GetMapping("/{id}")
    public ServiceOrderResponse findById(@PathVariable Long id) {
        return serviceOrderService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ServiceOrderResponse> create(@Valid @RequestBody ServiceOrderRequest request) {
        ServiceOrderResponse response = serviceOrderService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ServiceOrderResponse update(@PathVariable Long id, @Valid @RequestBody ServiceOrderRequest request) {
        return serviceOrderService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public ServiceOrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return serviceOrderService.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceOrderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
