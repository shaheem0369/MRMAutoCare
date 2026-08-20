package com.mrmautocare.mongodb.service;

import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.mongodb.document.ComplaintFeedback;
import com.mrmautocare.mongodb.repository.ComplaintFeedbackRepository;
import com.mrmautocare.service.OracleReferenceValidator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComplaintFeedbackService {
    private final ComplaintFeedbackRepository repository;
    private final OracleReferenceValidator references;
    public ComplaintFeedbackService(ComplaintFeedbackRepository repository, OracleReferenceValidator references) {
        this.repository = repository;
        this.references = references;
    }
    public List<ComplaintFeedback> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findBySubjectContainingIgnoreCaseOrStatusContainingIgnoreCaseOrderByCreatedAtDesc(query, query);
    }
    public ComplaintFeedback findById(String id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Complaint or feedback " + id + " was not found.")); }
    public ComplaintFeedback save(ComplaintFeedback item) {
        references.customer(item.getCustomerId());
        if (item.getVehicleId() != null) references.vehicle(item.getVehicleId());
        if (item.getBookingId() != null) references.booking(item.getBookingId());
        if (item.getId() != null) item.setCreatedAt(findById(item.getId()).getCreatedAt());
        item.setUpdatedAt(LocalDateTime.now());
        return repository.save(item);
    }
    public void delete(String id) { repository.delete(findById(id)); }
    public long count() { return repository.count(); }
    public long countOpenComplaints() { return repository.countByTypeAndStatusNotIn("COMPLAINT", List.of("RESOLVED", "CLOSED")); }
}
