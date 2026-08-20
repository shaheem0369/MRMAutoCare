package com.mrmautocare.service;

import com.mrmautocare.entity.ServiceBooking;
import com.mrmautocare.entity.Vehicle;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.repository.CustomerRepository;
import com.mrmautocare.repository.ServiceBookingRepository;
import com.mrmautocare.repository.TechnicianRepository;
import com.mrmautocare.repository.VehicleRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ServiceBookingService {
    private final ServiceBookingRepository repository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final TechnicianRepository technicianRepository;

    public ServiceBookingService(ServiceBookingRepository repository, CustomerRepository customerRepository,
                                 VehicleRepository vehicleRepository, TechnicianRepository technicianRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.technicianRepository = technicianRepository;
    }
    public List<ServiceBooking> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByStatusContainingIgnoreCaseOrServiceTypeContainingIgnoreCaseOrderByBookingDateDesc(query, query);
    }
    public List<ServiceBooking> recent() { return repository.findTop8ByOrderByBookingDateDesc(); }
    public ServiceBooking findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking " + id + " was not found.")); }
    public boolean exists(Long id) { return id != null && repository.existsById(id); }
    @Transactional public ServiceBooking save(ServiceBooking booking) {
        if (!customerRepository.existsById(booking.getCustomerId())) throw new BusinessRuleException("Select an existing Oracle customer.");
        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId()).orElseThrow(() -> new BusinessRuleException("Select an existing Oracle vehicle."));
        if (!vehicle.getCustomerId().equals(booking.getCustomerId())) throw new BusinessRuleException("The selected vehicle does not belong to the selected customer.");
        if (booking.getTechnicianId() != null && !technicianRepository.existsById(booking.getTechnicianId())) throw new BusinessRuleException("Select an existing Oracle technician.");
        if (booking.getId() != null) booking.preserveAuditFrom(findById(booking.getId()));
        return repository.save(booking);
    }
    @Transactional public void delete(Long id) {
        try { repository.delete(findById(id)); repository.flush(); }
        catch (DataIntegrityViolationException ex) { throw new BusinessRuleException("Booking is linked to an invoice and cannot be deleted."); }
    }
    public long count() { return repository.count(); }
    public long countByStatus(String status) { return repository.countByStatus(status); }
    public long countToday() {
        LocalDate today = LocalDate.now();
        return repository.countByBookingDateBetween(today.atStartOfDay(), today.plusDays(1).atStartOfDay());
    }
}
