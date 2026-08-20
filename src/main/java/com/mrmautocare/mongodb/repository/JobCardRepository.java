package com.mrmautocare.mongodb.repository;

import com.mrmautocare.mongodb.document.JobCard;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface JobCardRepository extends MongoRepository<JobCard, String> {
    List<JobCard> findByTitleContainingIgnoreCaseOrStatusContainingIgnoreCaseOrderByOpenedAtDesc(String title, String status);
    List<JobCard> findTop8ByOrderByUpdatedAtDesc();
    long countByStatus(String status);
    boolean existsByBookingId(Long bookingId);
}
