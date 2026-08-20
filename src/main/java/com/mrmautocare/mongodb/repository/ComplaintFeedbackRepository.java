package com.mrmautocare.mongodb.repository;

import com.mrmautocare.mongodb.document.ComplaintFeedback;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ComplaintFeedbackRepository extends MongoRepository<ComplaintFeedback, String> {
    List<ComplaintFeedback> findBySubjectContainingIgnoreCaseOrStatusContainingIgnoreCaseOrderByCreatedAtDesc(String subject, String status);
    long countByTypeAndStatusNotIn(String type, List<String> statuses);
}
