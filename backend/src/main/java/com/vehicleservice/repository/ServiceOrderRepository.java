package com.vehicleservice.repository;

import com.vehicleservice.entity.OrderStatus;
import com.vehicleservice.entity.ServiceOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {
    Page<ServiceOrder> findByStatus(OrderStatus status, Pageable pageable);
    
    List<ServiceOrder> findByVehicleId(Long vehicleId);
    
    long countByStatus(OrderStatus status);
    
    boolean existsByVehicleIdAndStatusIn(Long vehicleId, List<OrderStatus> statuses);
    
    boolean existsByVehicleCustomerIdAndStatusIn(Long customerId, List<OrderStatus> statuses);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM ServiceOrder o WHERE o.status IN (:statuses) AND o.orderDate >= :startOfMonth")
    BigDecimal sumRevenueSince(@Param("statuses") List<OrderStatus> statuses, @Param("startOfMonth") LocalDate startOfMonth);

    long countByOrderDate(LocalDate date);

    Page<ServiceOrder> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
