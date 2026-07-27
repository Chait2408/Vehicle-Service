package com.vehicleservice.repository;

import com.vehicleservice.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("SELECT c FROM Customer c WHERE LOWER(c.firstName) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(c.lastName) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(c.email) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR c.phone LIKE CONCAT('%',:search,'%')")
    Page<Customer> search(@Param("search") String search, Pageable pageable);
}
