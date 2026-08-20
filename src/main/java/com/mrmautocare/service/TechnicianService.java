package com.mrmautocare.service;

import com.mrmautocare.entity.Technician;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.repository.TechnicianRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TechnicianService {
    private final TechnicianRepository repository;
    public TechnicianService(TechnicianRepository repository) { this.repository = repository; }
    public List<Technician> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByFullNameContainingIgnoreCaseOrSpecializationContainingIgnoreCase(query, query);
    }
    public List<Technician> findActive() { return repository.findByActiveTrueOrderByFullNameAsc(); }
    public Technician findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Technician " + id + " was not found.")); }
    public boolean exists(Long id) { return id != null && repository.existsById(id); }
    @Transactional public Technician save(Technician technician) {
        if (technician.getId() != null) technician.preserveAuditFrom(findById(technician.getId()));
        return repository.save(technician);
    }
    @Transactional public void delete(Long id) {
        try { repository.delete(findById(id)); repository.flush(); }
        catch (DataIntegrityViolationException ex) { throw new BusinessRuleException("Technician is assigned to a booking and cannot be deleted."); }
    }
    public long count() { return repository.count(); }
}
