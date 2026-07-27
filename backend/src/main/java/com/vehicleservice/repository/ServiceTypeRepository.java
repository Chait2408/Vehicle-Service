package com.vehicleservice.repository;

import com.vehicleservice.entity.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceTypeRepository extends JpaRepository<ServiceType, Long> {
    List<ServiceType> findByActiveTrue();
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
}
