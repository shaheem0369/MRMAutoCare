package com.mrmautocare.mongodb.service;

import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.mongodb.document.ServiceHistoryLog;
import com.mrmautocare.mongodb.repository.ServiceHistoryLogRepository;
import com.mrmautocare.service.OracleReferenceValidator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceHistoryService {
    private final ServiceHistoryLogRepository repository;
    private final OracleReferenceValidator references;
    public ServiceHistoryService(ServiceHistoryLogRepository repository, OracleReferenceValidator references) {
        this.repository = repository;
        this.references = references;
    }
    public List<ServiceHistoryLog> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findBySummaryContainingIgnoreCaseOrderByServiceDateDesc(query);
    }
    public ServiceHistoryLog findById(String id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Service history " + id + " was not found.")); }
    public ServiceHistoryLog save(ServiceHistoryLog log) {
        references.vehicle(log.getVehicleId());
        references.booking(log.getBookingId());
        if (log.getId() == null && repository.existsByBookingId(log.getBookingId())) throw new BusinessRuleException("A service history entry already exists for this Oracle booking.");
        if (log.getId() != null) log.setCreatedAt(findById(log.getId()).getCreatedAt());
        return repository.save(log);
    }
    public void delete(String id) { repository.delete(findById(id)); }
    public long count() { return repository.count(); }
}
