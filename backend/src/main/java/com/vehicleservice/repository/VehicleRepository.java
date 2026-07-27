package com.vehicleservice.repository;

import com.vehicleservice.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByCustomerId(Long customerId);
    boolean existsByLicencePlate(String licencePlate);
    boolean existsByLicencePlateAndIdNot(String licencePlate, Long id);

    @Query("SELECT v FROM Vehicle v WHERE LOWER(v.make) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(v.model) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(v.licencePlate) LIKE LOWER(CONCAT('%',:search,'%'))")
    Page<Vehicle> search(@Param("search") String search, Pageable pageable);
}
