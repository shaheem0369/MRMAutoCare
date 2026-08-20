package com.mrmautocare.repository;

import com.mrmautocare.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByRegistrationNoContainingIgnoreCaseOrMakeContainingIgnoreCaseOrModelNameContainingIgnoreCase(
            String registrationNo, String make, String modelName);
    boolean existsByCustomerId(Long customerId);
}
