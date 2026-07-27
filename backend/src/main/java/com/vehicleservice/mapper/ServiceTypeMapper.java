package com.vehicleservice.mapper;

import com.vehicleservice.dto.request.ServiceTypeRequest;
import com.vehicleservice.dto.response.ServiceTypeResponse;
import com.vehicleservice.entity.ServiceType;

public class ServiceTypeMapper {

    public static ServiceTypeResponse toResponse(ServiceType entity) {
        if (entity == null) {
            return null;
        }
        return new ServiceTypeResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getBasePrice(),
                entity.getEstimatedHours(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static ServiceType toEntity(ServiceTypeRequest dto) {
        if (dto == null) {
            return null;
        }
        ServiceType serviceType = new ServiceType();
        serviceType.setName(dto.name());
        serviceType.setDescription(dto.description());
        serviceType.setBasePrice(dto.basePrice());
        serviceType.setEstimatedHours(dto.estimatedHours());
        serviceType.setActive(true);
        return serviceType;
    }
}
