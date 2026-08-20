package com.mrmautocare.mongodb.repository;

import com.mrmautocare.mongodb.document.TechnicianNote;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TechnicianNoteRepository extends MongoRepository<TechnicianNote, String> {
    List<TechnicianNote> findByNoteContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByCreatedAtDesc(String note, String category);
    List<TechnicianNote> findByJobCardIdOrderByCreatedAtDesc(String jobCardId);
}
