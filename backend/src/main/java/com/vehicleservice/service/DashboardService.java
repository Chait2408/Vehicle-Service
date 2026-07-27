package com.vehicleservice.service;

import com.vehicleservice.dto.response.DashboardSummaryResponse;
import com.vehicleservice.dto.response.ServiceOrderResponse;
import com.vehicleservice.entity.OrderStatus;
import com.vehicleservice.entity.ServiceOrder;
import com.vehicleservice.mapper.ServiceOrderMapper;
import com.vehicleservice.repository.CustomerRepository;
import com.vehicleservice.repository.ServiceOrderRepository;
import com.vehicleservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final ServiceOrderRepository serviceOrderRepository;

    public DashboardSummaryResponse getSummary() {
        log.info("Generating dashboard summary");
        
        long totalCustomers = customerRepository.count();
        long totalVehicles = vehicleRepository.count();
        long todaysOrders = serviceOrderRepository.countByOrderDate(LocalDate.now());

        Map<String, Long> ordersByStatus = new HashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            ordersByStatus.put(status.name(), serviceOrderRepository.countByStatus(status));
        }

        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        BigDecimal monthlyRevenue = serviceOrderRepository.sumRevenueSince(startOfMonth);
        
        List<ServiceOrder> recentOrderEntities = serviceOrderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 5)).getContent();
        List<ServiceOrderResponse> recentOrders = recentOrderEntities.stream()
                .map(ServiceOrderMapper::toResponse)
                .collect(Collectors.toList());

        return new DashboardSummaryResponse(
                totalCustomers,
                totalVehicles,
                todaysOrders,
                ordersByStatus,
                monthlyRevenue,
                recentOrders
        );
    }
}
