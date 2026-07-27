package com.vehicleservice.controller;

import com.vehicleservice.dto.request.ServiceTypeRequest;
import com.vehicleservice.dto.response.ServiceTypeResponse;
import com.vehicleservice.service.ServiceTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-types")
@RequiredArgsConstructor
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    @GetMapping
    public List<ServiceTypeResponse> findAll() {
        return serviceTypeService.findAll();
    }

    @GetMapping("/active")
    public List<ServiceTypeResponse> findAllActive() {
        return serviceTypeService.findAllActive();
    }

    @GetMapping("/{id}")
    public ServiceTypeResponse findById(@PathVariable Long id) {
        return serviceTypeService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ServiceTypeResponse> create(@Valid @RequestBody ServiceTypeRequest request) {
        ServiceTypeResponse response = serviceTypeService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ServiceTypeResponse update(@PathVariable Long id, @Valid @RequestBody ServiceTypeRequest request) {
        return serviceTypeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
