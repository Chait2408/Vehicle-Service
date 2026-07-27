package com.vehicleservice.repository;

import com.vehicleservice.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {
    List<ServiceItem> findByServiceOrderId(Long serviceOrderId);
}
