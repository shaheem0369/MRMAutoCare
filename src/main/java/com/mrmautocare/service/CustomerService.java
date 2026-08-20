package com.mrmautocare.service;

import com.mrmautocare.entity.Customer;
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
public class CustomerService {
    private final CustomerRepository repository;
    private final VehicleRepository vehicleRepository;

    public CustomerService(CustomerRepository repository, VehicleRepository vehicleRepository) {
        this.repository = repository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<Customer> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query, query);
    }
    public Customer findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer " + id + " was not found.")); }
    public boolean exists(Long id) { return id != null && repository.existsById(id); }
    public boolean emailInUse(String email, Long currentId) {
        if (email == null || email.isBlank()) return false;
        return currentId == null
                ? repository.existsByEmailIgnoreCase(email)
                : repository.existsByEmailIgnoreCaseAndIdNot(email, currentId);
    }
    @Transactional public Customer save(Customer customer) {
        if (customer.getId() != null) customer.preserveAuditFrom(findById(customer.getId()));
        return repository.save(customer);
    }
    @Transactional public void delete(Long id) {
        if (vehicleRepository.existsByCustomerId(id)) throw new BusinessRuleException("Delete or reassign this customer's vehicles first.");
        try { repository.delete(findById(id)); repository.flush(); }
        catch (DataIntegrityViolationException ex) { throw new BusinessRuleException("Customer is used by bookings or invoices and cannot be deleted."); }
    }
    public long count() { return repository.count(); }
}
