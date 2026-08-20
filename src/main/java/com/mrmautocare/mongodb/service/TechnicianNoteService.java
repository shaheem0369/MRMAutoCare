package com.mrmautocare.mongodb.service;

import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.mongodb.document.TechnicianNote;
import com.mrmautocare.mongodb.repository.TechnicianNoteRepository;
import com.mrmautocare.service.OracleReferenceValidator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TechnicianNoteService {
    private final TechnicianNoteRepository repository;
    private final OracleReferenceValidator references;
    public TechnicianNoteService(TechnicianNoteRepository repository, OracleReferenceValidator references) {
        this.repository = repository;
        this.references = references;
    }
    public List<TechnicianNote> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByNoteContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByCreatedAtDesc(query, query);
    }
    public TechnicianNote findById(String id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Technician note " + id + " was not found.")); }
    public TechnicianNote save(TechnicianNote note) {
        references.jobCard(note.getJobCardId());
        references.technician(note.getTechnicianId());
        return repository.save(note);
    }
    public void delete(String id) { repository.delete(findById(id)); }
    public long count() { return repository.count(); }
}
