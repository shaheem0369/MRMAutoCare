package com.mrmautocare.mongodb.repository;

import com.mrmautocare.mongodb.document.DiagnosticSummary;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DiagnosticSummaryRepository extends MongoRepository<DiagnosticSummary, String> {
    List<DiagnosticSummary> findByHealthStatusContainingIgnoreCaseOrderByScanDateDesc(String healthStatus);
    long countByHealthStatusIn(List<String> statuses);
}
