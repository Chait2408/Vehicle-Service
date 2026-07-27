package com.vehicleservice.service;

import com.vehicleservice.dto.request.CustomerRequest;
import com.vehicleservice.dto.response.CustomerResponse;
import com.vehicleservice.entity.Customer;
import com.vehicleservice.entity.OrderStatus;
import com.vehicleservice.exception.DuplicateResourceException;
import com.vehicleservice.exception.ResourceInUseException;
import com.vehicleservice.exception.ResourceNotFoundException;
import com.vehicleservice.mapper.CustomerMapper;
import com.vehicleservice.repository.CustomerRepository;
import com.vehicleservice.repository.ServiceOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ServiceOrderRepository serviceOrderRepository;

    public Page<CustomerResponse> findAll(Pageable pageable, String search) {
        log.info("Fetching customers. Search: {}", search);
        Page<Customer> customers;
        if (search == null || search.trim().isEmpty()) {
            customers = customerRepository.findAll(pageable);
        } else {
            customers = customerRepository.search(search.trim(), pageable);
        }
        return customers.map(CustomerMapper::toResponse);
    }

    public CustomerResponse findById(Long id) {
        log.info("Fetching customer with id: {}", id);
        Customer customer = getCustomerEntity(id);
        return CustomerMapper.toResponse(customer);
    }

    public CustomerResponse create(CustomerRequest request) {
        log.info("Creating new customer with email: {}", request.email());
        if (customerRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Customer already exists with email: " + request.email());
        }
        Customer customer = CustomerMapper.toEntity(request);
        Customer savedCustomer = customerRepository.save(customer);
        return CustomerMapper.toResponse(savedCustomer);
    }

    public CustomerResponse update(Long id, CustomerRequest request) {
        log.info("Updating customer with id: {}", id);
        Customer customer = getCustomerEntity(id);
        
        if (customerRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("Customer already exists with email: " + request.email());
        }

        CustomerMapper.updateEntity(customer, request);
        Customer updatedCustomer = customerRepository.save(customer);
        return CustomerMapper.toResponse(updatedCustomer);
    }

    public void delete(Long id) {
        log.info("Deleting customer with id: {}", id);
        Customer customer = getCustomerEntity(id);

        boolean hasActiveOrders = serviceOrderRepository.existsByVehicleCustomerIdAndStatusIn(
                id, Arrays.asList(OrderStatus.PENDING, OrderStatus.IN_PROGRESS, OrderStatus.COMPLETED)
        );

        if (hasActiveOrders) {
            throw new ResourceInUseException("Cannot delete customer with active service orders.");
        }

        customerRepository.delete(customer);
    }

    private Customer getCustomerEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }
}
