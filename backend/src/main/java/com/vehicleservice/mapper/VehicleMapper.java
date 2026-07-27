package com.vehicleservice.mapper;

import com.vehicleservice.dto.request.VehicleRequest;
import com.vehicleservice.dto.response.VehicleResponse;
import com.vehicleservice.entity.Customer;
import com.vehicleservice.entity.Vehicle;

public class VehicleMapper {

    public static VehicleResponse toResponse(Vehicle entity) {
        if (entity == null) {
            return null;
        }
        String customerName = null;
        Long customerId = null;
        if (entity.getCustomer() != null) {
            customerId = entity.getCustomer().getId();
            customerName = entity.getCustomer().getFirstName() + " " + entity.getCustomer().getLastName();
        }
        return new VehicleResponse(
                entity.getId(),
                customerId,
                customerName,
                entity.getMake(),
                entity.getModel(),
                entity.getYear(),
                entity.getLicencePlate(),
                entity.getColor(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static Vehicle toEntity(VehicleRequest dto, Customer customer) {
        if (dto == null) {
            return null;
        }
        Vehicle vehicle = new Vehicle();
        vehicle.setCustomer(customer);
        vehicle.setMake(dto.make());
        vehicle.setModel(dto.model());
        vehicle.setYear(dto.year());
        vehicle.setLicencePlate(dto.licencePlate());
        vehicle.setColor(dto.color());
        return vehicle;
    }
}
