package com.vehicleservice.mapper;

import com.vehicleservice.dto.request.ServiceOrderRequest;
import com.vehicleservice.dto.response.ServiceItemResponse;
import com.vehicleservice.dto.response.ServiceOrderResponse;
import com.vehicleservice.entity.ServiceItem;
import com.vehicleservice.entity.ServiceOrder;
import com.vehicleservice.entity.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ServiceOrderMapper {

    public static ServiceOrderResponse toResponse(ServiceOrder entity) {
        if (entity == null) {
            return null;
        }
        
        String vehicleSummary = null;
        String customerName = null;
        Long vehicleId = null;
        
        if (entity.getVehicle() != null) {
            vehicleId = entity.getVehicle().getId();
            vehicleSummary = entity.getVehicle().getYear() + " " + entity.getVehicle().getMake() + " " + entity.getVehicle().getModel() + " — " + entity.getVehicle().getLicencePlate();
            if (entity.getVehicle().getCustomer() != null) {
                customerName = entity.getVehicle().getCustomer().getFirstName() + " " + entity.getVehicle().getCustomer().getLastName();
            }
        }

        List<ServiceItemResponse> items = new ArrayList<>();
        if (entity.getItems() != null) {
            items = entity.getItems().stream().map(item -> {
                String serviceTypeName = (item.getServiceType() != null) ? item.getServiceType().getName() : null;
                return new ServiceItemResponse(
                        item.getId(),
                        serviceTypeName,
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getLineTotal(),
                        item.getNotes()
                );
            }).collect(Collectors.toList());
        }

        return new ServiceOrderResponse(
                entity.getId(),
                vehicleId,
                vehicleSummary,
                customerName,
                entity.getStatus().name(),
                entity.getOrderDate(),
                entity.getTotalAmount(),
                entity.getNotes(),
                items,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static ServiceOrder toEntity(ServiceOrderRequest dto, Vehicle vehicle) {
        if (dto == null) {
            return null;
        }
        ServiceOrder order = new ServiceOrder();
        order.setVehicle(vehicle);
        order.setOrderDate(dto.orderDate());
        order.setNotes(dto.notes());
        // Items are handled separately in the service layer
        return order;
    }
}
