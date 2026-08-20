package com.mrmautocare.mongodb.service;

import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.mongodb.document.DiagnosticSummary;
import com.mrmautocare.mongodb.repository.DiagnosticSummaryRepository;
import com.mrmautocare.service.OracleReferenceValidator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiagnosticSummaryService {
    private final DiagnosticSummaryRepository repository;
    private final OracleReferenceValidator references;
    public DiagnosticSummaryService(DiagnosticSummaryRepository repository, OracleReferenceValidator references) {
        this.repository = repository;
        this.references = references;
    }
    public List<DiagnosticSummary> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByHealthStatusContainingIgnoreCaseOrderByScanDateDesc(query);
    }
    public DiagnosticSummary findById(String id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Diagnostic summary " + id + " was not found.")); }
    public DiagnosticSummary save(DiagnosticSummary summary) {
        references.vehicle(summary.getVehicleId());
        references.booking(summary.getBookingId());
        references.optionalJobCard(summary.getJobCardId());
        if (summary.getId() != null) summary.setCreatedAt(findById(summary.getId()).getCreatedAt());
        return repository.save(summary);
    }
    public void delete(String id) { repository.delete(findById(id)); }
    public long count() { return repository.count(); }
    public long countAttention() { return repository.countByHealthStatusIn(List.of("ATTENTION", "CRITICAL")); }
}
