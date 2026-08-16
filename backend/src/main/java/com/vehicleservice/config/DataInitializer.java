package com.vehicleservice.config;

import com.vehicleservice.entity.*;
import com.vehicleservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final ServiceOrderRepository serviceOrderRepository;

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0) {
            log.info("Data already exists, skipping initialization");
            return;
        }

        log.info("Initializing sample data...");

        // 1. Create Customers
        List<Customer> customers = new ArrayList<>();
        customers.add(new Customer(null, "Rahul", "Sharma", "rahul.sharma@example.com", "9876543210", "123, MG Road, Bangalore", null, null, null));
        customers.add(new Customer(null, "Priya", "Patel", "priya.patel@example.com", "9876543211", "456, SV Road, Mumbai", null, null, null));
        customers.add(new Customer(null, "Amit", "Singh", "amit.singh@example.com", "9876543212", "789, CP, New Delhi", null, null, null));
        customers.add(new Customer(null, "Sneha", "Reddy", "sneha.reddy@example.com", "9876543213", "101, Jubilee Hills, Hyderabad", null, null, null));
        customers.add(new Customer(null, "Vikram", "Desai", "vikram.desai@example.com", "9876543214", "202, CG Road, Ahmedabad", null, null, null));
        customers = customerRepository.saveAll(customers);

        // 2. Create Vehicles
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(new Vehicle(null, customers.get(0), "Maruti Suzuki", "Swift", 2019, "KA-01-AB-1234", "White", null, null, null));
        vehicles.add(new Vehicle(null, customers.get(0), "Hyundai", "i20", 2021, "KA-01-CD-5678", "Red", null, null, null));
        vehicles.add(new Vehicle(null, customers.get(1), "Toyota", "Innova Crysta", 2020, "MH-02-EF-9012", "Silver", null, null, null));
        vehicles.add(new Vehicle(null, customers.get(1), "Honda", "City", 2018, "MH-02-GH-3456", "Black", null, null, null));
        vehicles.add(new Vehicle(null, customers.get(2), "Tata", "Nexon", 2022, "DL-03-IJ-7890", "Blue", null, null, null));
        vehicles.add(new Vehicle(null, customers.get(2), "Mahindra", "Thar", 2023, "DL-03-KL-1234", "Black", null, null, null));
        vehicles.add(new Vehicle(null, customers.get(3), "Kia", "Seltos", 2021, "TS-09-MN-5678", "White", null, null, null));
        vehicles.add(new Vehicle(null, customers.get(4), "Volkswagen", "Polo", 2017, "GJ-01-PQ-9012", "Red", null, null, null));
        vehicles.add(new Vehicle(null, customers.get(4), "MG", "Hector", 2022, "GJ-01-RS-3456", "Silver", null, null, null));
        vehicles = vehicleRepository.saveAll(vehicles);

        // 3. Create Service Types
        List<ServiceType> serviceTypes = new ArrayList<>();
        serviceTypes.add(new ServiceType(null, "Oil Change", "Engine oil and filter replacement", new BigDecimal("1500.00"), new BigDecimal("1.0"), true, null, null));
        serviceTypes.add(new ServiceType(null, "Brake Inspection", "Complete brake system check", new BigDecimal("800.00"), new BigDecimal("1.5"), true, null, null));
        serviceTypes.add(new ServiceType(null, "Tire Rotation", "Rotate tires for even wear", new BigDecimal("600.00"), new BigDecimal("0.5"), true, null, null));
        serviceTypes.add(new ServiceType(null, "Engine Diagnostic", "Computer diagnostic check", new BigDecimal("2000.00"), new BigDecimal("1.0"), true, null, null));
        serviceTypes.add(new ServiceType(null, "Air Filter Replacement", "Cabin and engine air filters", new BigDecimal("500.00"), new BigDecimal("0.5"), true, null, null));
        serviceTypes.add(new ServiceType(null, "Wheel Alignment", "Computerized 4-wheel alignment", new BigDecimal("1200.00"), new BigDecimal("1.5"), true, null, null));
        serviceTypes.add(new ServiceType(null, "Battery Check", "Battery health and voltage test", new BigDecimal("400.00"), new BigDecimal("0.5"), true, null, null));
        serviceTypes.add(new ServiceType(null, "Coolant Flush", "Radiator flush and coolant replacement", new BigDecimal("1800.00"), new BigDecimal("1.5"), true, null, null));
        serviceTypes.add(new ServiceType(null, "Transmission Service", "Transmission fluid change", new BigDecimal("3500.00"), new BigDecimal("2.0"), true, null, null));
        serviceTypes.add(new ServiceType(null, "Full Vehicle Inspection", "Comprehensive bumper-to-bumper check", new BigDecimal("2500.00"), new BigDecimal("2.5"), true, null, null));
        serviceTypes = serviceTypeRepository.saveAll(serviceTypes);

        // Use UTC date to match dashboard queries (serverTimezone=UTC in JDBC URL)
        LocalDate today = LocalDate.now(ZoneId.of("UTC"));

        // 4. Create Service Orders — deliberate mix of statuses and dates for dashboard testing
        List<ServiceOrder> orders = new ArrayList<>();

        // TODAY orders (will appear in "Today's Orders" counter)
        orders.add(createOrder(vehicles.get(0), OrderStatus.PENDING, today,
                "Engine making noise on startup", serviceTypes, List.of(0, 3)));
        orders.add(createOrder(vehicles.get(2), OrderStatus.IN_PROGRESS, today,
                "Regular maintenance schedule", serviceTypes, List.of(0, 2, 4)));

        // COMPLETED this month — counts toward monthly revenue
        orders.add(createOrder(vehicles.get(4), OrderStatus.COMPLETED, today.minusDays(3),
                "Squeaking brakes", serviceTypes, List.of(1)));
        orders.add(createOrder(vehicles.get(8), OrderStatus.COMPLETED, today.minusDays(2),
                "Battery dying frequently", serviceTypes, List.of(6, 8)));

        // DELIVERED this month — counts toward monthly revenue
        orders.add(createOrder(vehicles.get(1), OrderStatus.DELIVERED, today.minusDays(7),
                "Full checkup before road trip", serviceTypes, List.of(9, 5)));
        orders.add(createOrder(vehicles.get(6), OrderStatus.DELIVERED, today.minusDays(10),
                "AC not cooling", serviceTypes, List.of(3, 7)));

        // Other historical orders
        orders.add(createOrder(vehicles.get(3), OrderStatus.PENDING, today.minusDays(5),
                "Wheel vibration at highway speeds", serviceTypes, List.of(5, 2)));
        orders.add(createOrder(vehicles.get(7), OrderStatus.CANCELLED, today.minusDays(12),
                "Customer rescheduled", serviceTypes, List.of(6)));

        serviceOrderRepository.saveAll(orders);
        log.info("Sample data initialized successfully. Created {} service orders.", orders.size());
    }

    private ServiceOrder createOrder(Vehicle vehicle, OrderStatus status, LocalDate date,
                                     String notes, List<ServiceType> serviceTypes, List<Integer> itemIndices) {
        ServiceOrder order = new ServiceOrder();
        order.setVehicle(vehicle);
        order.setStatus(status);
        order.setOrderDate(date);
        order.setNotes(notes);

        List<ServiceItem> items = new ArrayList<>();
        for (int idx : itemIndices) {
            ServiceType st = serviceTypes.get(idx);
            ServiceItem item = new ServiceItem();
            item.setServiceOrder(order);
            item.setServiceType(st);
            item.setQuantity(1);
            item.setUnitPrice(st.getBasePrice());
            items.add(item);
        }
        order.setItems(items);
        order.recalculateTotal();
        return order;
    }
}
