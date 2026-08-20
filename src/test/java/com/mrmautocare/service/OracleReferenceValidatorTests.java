package com.mrmautocare.service;

import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.mongodb.repository.JobCardRepository;
import com.mrmautocare.repository.CustomerRepository;
import com.mrmautocare.repository.ServiceBookingRepository;
import com.mrmautocare.repository.TechnicianRepository;
import com.mrmautocare.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OracleReferenceValidatorTests {
    private CustomerRepository customers;
    private VehicleRepository vehicles;
    private ServiceBookingRepository bookings;
    private TechnicianRepository technicians;
    private JobCardRepository jobCards;
    private OracleReferenceValidator validator;

    @BeforeEach
    void setUp() {
        customers = mock(CustomerRepository.class);
        vehicles = mock(VehicleRepository.class);
        bookings = mock(ServiceBookingRepository.class);
        technicians = mock(TechnicianRepository.class);
        jobCards = mock(JobCardRepository.class);
        validator = new OracleReferenceValidator(customers, vehicles, bookings, technicians, jobCards);
    }

    @Test
    void acceptsExistingOracleReferences() {
        when(customers.existsById(1001L)).thenReturn(true);
        when(vehicles.existsById(1001L)).thenReturn(true);
        when(bookings.existsById(1001L)).thenReturn(true);
        when(technicians.existsById(1001L)).thenReturn(true);

        assertDoesNotThrow(() -> {
            validator.customer(1001L);
            validator.vehicle(1001L);
            validator.booking(1001L);
            validator.technician(1001L);
        });
    }

    @Test
    void rejectsMissingOracleVehicleBeforeMongoSave() {
        when(vehicles.existsById(9999L)).thenReturn(false);
        assertThrows(BusinessRuleException.class, () -> validator.vehicle(9999L));
    }
}
