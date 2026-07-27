package com.vehicleservice.service;

import com.vehicleservice.dto.request.ServiceTypeRequest;
import com.vehicleservice.dto.response.ServiceTypeResponse;
import com.vehicleservice.entity.ServiceType;
import com.vehicleservice.exception.DuplicateResourceException;
import com.vehicleservice.exception.ResourceNotFoundException;
import com.vehicleservice.mapper.ServiceTypeMapper;
import com.vehicleservice.repository.ServiceTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;

    public List<ServiceTypeResponse> findAll() {
        log.info("Fetching all service types");
        return serviceTypeRepository.findAll().stream()
                .map(ServiceTypeMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<ServiceTypeResponse> findAllActive() {
        log.info("Fetching all active service types");
        return serviceTypeRepository.findByActiveTrue().stream()
                .map(ServiceTypeMapper::toResponse)
                .collect(Collectors.toList());
    }

    public ServiceTypeResponse findById(Long id) {
        log.info("Fetching service type with id: {}", id);
        ServiceType serviceType = getServiceTypeEntity(id);
        return ServiceTypeMapper.toResponse(serviceType);
    }

    public ServiceTypeResponse create(ServiceTypeRequest request) {
        log.info("Creating new service type: {}", request.name());
        if (serviceTypeRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("ServiceType already exists with name: " + request.name());
        }
        ServiceType serviceType = ServiceTypeMapper.toEntity(request);
        ServiceType savedServiceType = serviceTypeRepository.save(serviceType);
        return ServiceTypeMapper.toResponse(savedServiceType);
    }

    public ServiceTypeResponse update(Long id, ServiceTypeRequest request) {
        log.info("Updating service type with id: {}", id);
        ServiceType serviceType = getServiceTypeEntity(id);

        if (serviceTypeRepository.existsByNameAndIdNot(request.name(), id)) {
            throw new DuplicateResourceException("ServiceType already exists with name: " + request.name());
        }

        serviceType.setName(request.name());
        serviceType.setDescription(request.description());
        serviceType.setBasePrice(request.basePrice());
        serviceType.setEstimatedHours(request.estimatedHours());

        ServiceType updatedServiceType = serviceTypeRepository.save(serviceType);
        return ServiceTypeMapper.toResponse(updatedServiceType);
    }

    public void delete(Long id) {
        log.info("Soft-deleting service type with id: {}", id);
        ServiceType serviceType = getServiceTypeEntity(id);
        serviceType.setActive(false);
        serviceTypeRepository.save(serviceType);
    }

    private ServiceType getServiceTypeEntity(Long id) {
        return serviceTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceType", "id", id));
    }
}
