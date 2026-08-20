package com.mrmautocare.service;

import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.mongodb.repository.JobCardRepository;
import com.mrmautocare.repository.*;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Service
public class OracleReferenceValidator {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceBookingRepository bookings;
    private final TechnicianRepository technicians;
    private final JobCardRepository jobCards;

    public OracleReferenceValidator(CustomerRepository customers, VehicleRepository vehicles,
                                    ServiceBookingRepository bookings, TechnicianRepository technicians,
                                    JobCardRepository jobCards) {
        this.customers = customers;
        this.vehicles = vehicles;
        this.bookings = bookings;
        this.technicians = technicians;
        this.jobCards = jobCards;
    }
    public void customer(Long id) { if (id == null || !customers.existsById(id)) throw new BusinessRuleException("Oracle customer " + id + " does not exist."); }
    public void vehicle(Long id) { if (id == null || !vehicles.existsById(id)) throw new BusinessRuleException("Oracle vehicle " + id + " does not exist."); }
    public void booking(Long id) { if (id == null || !bookings.existsById(id)) throw new BusinessRuleException("Oracle booking " + id + " does not exist."); }
    public void technician(Long id) { if (id == null || !technicians.existsById(id)) throw new BusinessRuleException("Oracle technician " + id + " does not exist."); }
    public void jobCard(String id) {
        if (id == null || !ObjectId.isValid(id) || !jobCards.existsById(id)) throw new BusinessRuleException("MongoDB job card " + id + " does not exist.");
    }
    public void optionalJobCard(String id) { if (id != null && !id.isBlank()) jobCard(id); }
}
