package com.vehicleservice.mapper;

import com.vehicleservice.dto.request.CustomerRequest;
import com.vehicleservice.dto.response.CustomerResponse;
import com.vehicleservice.entity.Customer;

public class CustomerMapper {

    public static CustomerResponse toResponse(Customer entity) {
        if (entity == null) {
            return null;
        }
        int vehicleCount = (entity.getVehicles() != null) ? entity.getVehicles().size() : 0;
        return new CustomerResponse(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getAddress(),
                vehicleCount,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static Customer toEntity(CustomerRequest dto) {
        if (dto == null) {
            return null;
        }
        Customer customer = new Customer();
        customer.setFirstName(dto.firstName());
        customer.setLastName(dto.lastName());
        customer.setEmail(dto.email());
        customer.setPhone(dto.phone());
        customer.setAddress(dto.address());
        return customer;
    }

    public static void updateEntity(Customer entity, CustomerRequest dto) {
        if (entity == null || dto == null) {
            return;
        }
        entity.setFirstName(dto.firstName());
        entity.setLastName(dto.lastName());
        entity.setEmail(dto.email());
        entity.setPhone(dto.phone());
        entity.setAddress(dto.address());
    }
}
