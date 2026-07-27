package com.vehicleservice.service;

import com.vehicleservice.dto.request.VehicleRequest;
import com.vehicleservice.dto.response.VehicleResponse;
import com.vehicleservice.entity.Customer;
import com.vehicleservice.entity.OrderStatus;
import com.vehicleservice.entity.Vehicle;
import com.vehicleservice.exception.DuplicateResourceException;
import com.vehicleservice.exception.ResourceInUseException;
import com.vehicleservice.exception.ResourceNotFoundException;
import com.vehicleservice.mapper.VehicleMapper;
import com.vehicleservice.repository.CustomerRepository;
import com.vehicleservice.repository.ServiceOrderRepository;
import com.vehicleservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final ServiceOrderRepository serviceOrderRepository;

    public Page<VehicleResponse> findAll(Pageable pageable, String search) {
        log.info("Fetching vehicles. Search: {}", search);
        Page<Vehicle> vehicles;
        if (search == null || search.trim().isEmpty()) {
            vehicles = vehicleRepository.findAll(pageable);
        } else {
            vehicles = vehicleRepository.search(search.trim(), pageable);
        }
        return vehicles.map(VehicleMapper::toResponse);
    }

    public VehicleResponse findById(Long id) {
        log.info("Fetching vehicle with id: {}", id);
        Vehicle vehicle = getVehicleEntity(id);
        return VehicleMapper.toResponse(vehicle);
    }

    public List<VehicleResponse> findByCustomerId(Long customerId) {
        log.info("Fetching vehicles for customerId: {}", customerId);
        return vehicleRepository.findByCustomerId(customerId).stream()
                .map(VehicleMapper::toResponse)
                .collect(Collectors.toList());
    }

    public VehicleResponse create(VehicleRequest request) {
        log.info("Creating new vehicle for customerId: {}", request.customerId());
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", request.customerId()));

        if (vehicleRepository.existsByLicencePlate(request.licencePlate())) {
            throw new DuplicateResourceException("Vehicle already exists with licence plate: " + request.licencePlate());
        }

        Vehicle vehicle = VehicleMapper.toEntity(request, customer);
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return VehicleMapper.toResponse(savedVehicle);
    }

    public VehicleResponse update(Long id, VehicleRequest request) {
        log.info("Updating vehicle with id: {}", id);
        Vehicle vehicle = getVehicleEntity(id);

        if (vehicleRepository.existsByLicencePlateAndIdNot(request.licencePlate(), id)) {
            throw new DuplicateResourceException("Vehicle already exists with licence plate: " + request.licencePlate());
        }

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", request.customerId()));

        vehicle.setCustomer(customer);
        vehicle.setMake(request.make());
        vehicle.setModel(request.model());
        vehicle.setYear(request.year());
        vehicle.setLicencePlate(request.licencePlate());
        vehicle.setColor(request.color());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return VehicleMapper.toResponse(updatedVehicle);
    }

    public void delete(Long id) {
        log.info("Deleting vehicle with id: {}", id);
        Vehicle vehicle = getVehicleEntity(id);

        boolean hasActiveOrders = serviceOrderRepository.existsByVehicleIdAndStatusIn(
                id, Arrays.asList(OrderStatus.PENDING, OrderStatus.IN_PROGRESS, OrderStatus.COMPLETED)
        );

        if (hasActiveOrders) {
            throw new ResourceInUseException("Cannot delete vehicle with active service orders.");
        }

        vehicleRepository.delete(vehicle);
    }

    private Vehicle getVehicleEntity(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", id));
    }
}
