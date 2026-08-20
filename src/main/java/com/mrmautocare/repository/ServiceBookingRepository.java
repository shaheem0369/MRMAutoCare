package com.mrmautocare.repository;

import com.mrmautocare.entity.ServiceBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ServiceBookingRepository extends JpaRepository<ServiceBooking, Long> {
    List<ServiceBooking> findByStatusContainingIgnoreCaseOrServiceTypeContainingIgnoreCaseOrderByBookingDateDesc(String status, String serviceType);
    List<ServiceBooking> findTop8ByOrderByBookingDateDesc();
    long countByStatus(String status);
    long countByBookingDateBetween(LocalDateTime start, LocalDateTime end);
}
