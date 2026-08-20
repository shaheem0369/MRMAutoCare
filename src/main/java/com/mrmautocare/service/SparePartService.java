package com.mrmautocare.service;

import com.mrmautocare.entity.SparePart;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.repository.SparePartRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SparePartService {
    private final SparePartRepository repository;
    public SparePartService(SparePartRepository repository) { this.repository = repository; }
    public List<SparePart> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByPartCodeContainingIgnoreCaseOrPartNameContainingIgnoreCase(query, query);
    }
    public SparePart findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Spare part " + id + " was not found.")); }
    public boolean exists(Long id) { return id != null && repository.existsById(id); }
    @Transactional public SparePart save(SparePart part) {
        if (part.getId() != null) part.preserveAuditFrom(findById(part.getId()));
        return repository.save(part);
    }
    @Transactional public void delete(Long id) {
        try { repository.delete(findById(id)); repository.flush(); }
        catch (DataIntegrityViolationException ex) { throw new BusinessRuleException("Spare part is used by an invoice item and cannot be deleted."); }
    }
    public long count() { return repository.count(); }
    public long countLowStock() { return repository.countLowStock(); }
}
