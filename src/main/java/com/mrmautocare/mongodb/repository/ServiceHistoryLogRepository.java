package com.mrmautocare.mongodb.repository;

import com.mrmautocare.mongodb.document.ServiceHistoryLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ServiceHistoryLogRepository extends MongoRepository<ServiceHistoryLog, String> {
    List<ServiceHistoryLog> findBySummaryContainingIgnoreCaseOrderByServiceDateDesc(String summary);
    List<ServiceHistoryLog> findByVehicleIdOrderByServiceDateDesc(Long vehicleId);
    boolean existsByBookingId(Long bookingId);
}
