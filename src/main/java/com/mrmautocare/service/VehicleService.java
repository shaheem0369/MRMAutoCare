package com.mrmautocare.service;

import com.mrmautocare.entity.Vehicle;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.repository.CustomerRepository;
import com.mrmautocare.repository.VehicleRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VehicleService {
    private final VehicleRepository repository;
    private final CustomerRepository customerRepository;

    public VehicleService(VehicleRepository repository, CustomerRepository customerRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
    }
    public List<Vehicle> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByRegistrationNoContainingIgnoreCaseOrMakeContainingIgnoreCaseOrModelNameContainingIgnoreCase(query, query, query);
    }
    public Vehicle findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehicle " + id + " was not found.")); }
    public boolean exists(Long id) { return id != null && repository.existsById(id); }
    @Transactional public Vehicle save(Vehicle vehicle) {
        if (!customerRepository.existsById(vehicle.getCustomerId())) throw new BusinessRuleException("Select an existing Oracle customer.");
        if (vehicle.getId() != null) vehicle.preserveAuditFrom(findById(vehicle.getId()));
        return repository.save(vehicle);
    }
    @Transactional public void delete(Long id) {
        try { repository.delete(findById(id)); repository.flush(); }
        catch (DataIntegrityViolationException ex) { throw new BusinessRuleException("Vehicle is used by a booking and cannot be deleted."); }
    }
    public long count() { return repository.count(); }
}
