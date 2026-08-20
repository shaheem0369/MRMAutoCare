package com.mrmautocare.repository;

import com.mrmautocare.entity.Technician;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TechnicianRepository extends JpaRepository<Technician, Long> {
    List<Technician> findByFullNameContainingIgnoreCaseOrSpecializationContainingIgnoreCase(String name, String specialization);
    List<Technician> findByActiveTrueOrderByFullNameAsc();
}
