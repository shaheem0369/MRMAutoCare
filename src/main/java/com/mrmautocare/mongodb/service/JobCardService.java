package com.mrmautocare.mongodb.service;

import com.mrmautocare.entity.SparePart;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.mongodb.document.JobCard;
import com.mrmautocare.mongodb.document.JobCardPart;
import com.mrmautocare.mongodb.repository.JobCardRepository;
import com.mrmautocare.repository.SparePartRepository;
import com.mrmautocare.service.OracleReferenceValidator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class JobCardService {
    private final JobCardRepository repository;
    private final OracleReferenceValidator references;
    private final SparePartRepository spareParts;
    public JobCardService(JobCardRepository repository, OracleReferenceValidator references, SparePartRepository spareParts) {
        this.repository = repository;
        this.references = references;
        this.spareParts = spareParts;
    }
    public List<JobCard> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByTitleContainingIgnoreCaseOrStatusContainingIgnoreCaseOrderByOpenedAtDesc(query, query);
    }
    public List<JobCard> recent() { return repository.findTop8ByOrderByUpdatedAtDesc(); }
    public JobCard findById(String id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Job card " + id + " was not found.")); }
    public JobCard save(JobCard card) {
        references.vehicle(card.getVehicleId());
        references.booking(card.getBookingId());
        normalizeParts(card);
        if (card.getId() == null && repository.existsByBookingId(card.getBookingId())) throw new BusinessRuleException("A job card already exists for this Oracle booking.");
        card.setUpdatedAt(LocalDateTime.now());
        if ("COMPLETED".equals(card.getStatus()) && card.getCompletedAt() == null) card.setCompletedAt(LocalDateTime.now());
        return repository.save(card);
    }

    private void normalizeParts(JobCard card) {
        Map<Long, Integer> requested = new LinkedHashMap<>();
        for (JobCardPart usage : card.getParts()) {
            if (usage == null || usage.getSparePartId() == null) continue;
            int quantity = usage.getQuantity() == null ? 0 : usage.getQuantity();
            if (quantity < 1) throw new BusinessRuleException("Spare-part quantities must be at least one.");
            requested.merge(usage.getSparePartId(), quantity, Integer::sum);
        }

        List<JobCardPart> normalized = new ArrayList<>();
        for (Map.Entry<Long, Integer> request : requested.entrySet()) {
            SparePart part = spareParts.findById(request.getKey())
                    .orElseThrow(() -> new BusinessRuleException("Select an existing Oracle spare part."));
            if (request.getValue() > part.getQuantityInStock()) {
                throw new BusinessRuleException(part.getPartName() + " only has " + part.getQuantityInStock() + " item(s) in stock.");
            }
            JobCardPart usage = new JobCardPart();
            usage.setSparePartId(part.getId());
            usage.setPartCode(part.getPartCode());
            usage.setPartName(part.getPartName());
            usage.setQuantity(request.getValue());
            usage.setUnitPrice(part.getUnitPrice());
            usage.calculateLineTotal();
            normalized.add(usage);
        }
        card.setParts(normalized);
        card.calculatePartsTotal();
    }
    public void delete(String id) { repository.delete(findById(id)); }
    public long count() { return repository.count(); }
    public long countOpen() { return repository.countByStatus("OPEN") + repository.countByStatus("IN_PROGRESS") + repository.countByStatus("WAITING_FOR_PARTS"); }
}
