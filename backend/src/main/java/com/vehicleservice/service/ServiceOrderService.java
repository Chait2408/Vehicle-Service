package com.vehicleservice.service;

import com.vehicleservice.dto.request.ServiceOrderRequest;
import com.vehicleservice.dto.request.StatusUpdateRequest;
import com.vehicleservice.dto.response.ServiceOrderResponse;
import com.vehicleservice.entity.OrderStatus;
import com.vehicleservice.entity.ServiceItem;
import com.vehicleservice.entity.ServiceOrder;
import com.vehicleservice.entity.ServiceType;
import com.vehicleservice.entity.Vehicle;
import com.vehicleservice.exception.InvalidStatusTransitionException;
import com.vehicleservice.exception.ResourceInUseException;
import com.vehicleservice.exception.ResourceNotFoundException;
import com.vehicleservice.mapper.ServiceOrderMapper;
import com.vehicleservice.repository.ServiceOrderRepository;
import com.vehicleservice.repository.ServiceTypeRepository;
import com.vehicleservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ServiceOrderService {

    private final ServiceOrderRepository serviceOrderRepository;
    private final VehicleRepository vehicleRepository;
    private final ServiceTypeRepository serviceTypeRepository;

    public Page<ServiceOrderResponse> findAll(Pageable pageable, String status) {
        log.info("Fetching service orders. Status: {}", status);
        Page<ServiceOrder> orders;
        if (status != null && !status.trim().isEmpty()) {
            try {
                OrderStatus orderStatus = OrderStatus.valueOf(status.trim().toUpperCase());
                orders = serviceOrderRepository.findByStatus(orderStatus, pageable);
            } catch (IllegalArgumentException e) {
                // If invalid status passed, could throw an exception or fallback to findAll.
                orders = serviceOrderRepository.findAll(pageable);
            }
        } else {
            orders = serviceOrderRepository.findAll(pageable);
        }
        return orders.map(ServiceOrderMapper::toResponse);
    }

    public ServiceOrderResponse findById(Long id) {
        log.info("Fetching service order with id: {}", id);
        ServiceOrder order = getServiceOrderEntity(id);
        return ServiceOrderMapper.toResponse(order);
    }

    public ServiceOrderResponse create(ServiceOrderRequest request) {
        log.info("Creating new service order for vehicleId: {}", request.vehicleId());
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", request.vehicleId()));

        ServiceOrder order = ServiceOrderMapper.toEntity(request, vehicle);
        order.setItems(buildServiceItems(request, order));
        order.recalculateTotal();

        ServiceOrder savedOrder = serviceOrderRepository.save(order);
        return ServiceOrderMapper.toResponse(savedOrder);
    }

    public ServiceOrderResponse update(Long id, ServiceOrderRequest request) {
        log.info("Updating service order with id: {}", id);
        ServiceOrder order = getServiceOrderEntity(id);

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", request.vehicleId()));

        order.setVehicle(vehicle);
        order.setOrderDate(request.orderDate());
        order.setNotes(request.notes());

        // Clear existing items and replace with new ones
        order.getItems().clear();
        order.getItems().addAll(buildServiceItems(request, order));
        
        order.recalculateTotal();

        ServiceOrder updatedOrder = serviceOrderRepository.save(order);
        return ServiceOrderMapper.toResponse(updatedOrder);
    }

    public ServiceOrderResponse updateStatus(Long id, StatusUpdateRequest request) {
        log.info("Updating status of service order {} to {}", id, request.status());
        ServiceOrder order = getServiceOrderEntity(id);

        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(request.status().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusTransitionException("Invalid status: " + request.status());
        }

        if (!OrderStatus.isValidTransition(order.getStatus(), newStatus)) {
            throw new InvalidStatusTransitionException("Invalid transition from " + order.getStatus() + " to " + newStatus);
        }

        order.setStatus(newStatus);
        ServiceOrder updatedOrder = serviceOrderRepository.save(order);
        return ServiceOrderMapper.toResponse(updatedOrder);
    }

    public void delete(Long id) {
        log.info("Deleting service order with id: {}", id);
        ServiceOrder order = getServiceOrderEntity(id);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResourceInUseException("Can only delete orders in PENDING status.");
        }

        serviceOrderRepository.delete(order);
    }

    private ServiceOrder getServiceOrderEntity(Long id) {
        return serviceOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceOrder", "id", id));
    }

    private List<ServiceItem> buildServiceItems(ServiceOrderRequest request, ServiceOrder order) {
        List<ServiceItem> items = new ArrayList<>();
        if (request.items() != null) {
            for (var itemReq : request.items()) {
                ServiceType serviceType = serviceTypeRepository.findById(itemReq.serviceTypeId())
                        .orElseThrow(() -> new ResourceNotFoundException("ServiceType", "id", itemReq.serviceTypeId()));

                ServiceItem item = new ServiceItem();
                item.setServiceOrder(order);
                item.setServiceType(serviceType);
                item.setQuantity(itemReq.quantity());
                item.setUnitPrice(itemReq.unitPrice());
                item.setNotes(itemReq.notes());
                
                items.add(item);
            }
        }
        return items;
    }
}
