package com.mrmautocare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "SERVICE_BOOKING")
public class ServiceBooking extends BaseOracleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "booking_seq")
    @SequenceGenerator(name = "booking_seq", sequenceName = "SEQ_SERVICE_BOOKING", allocationSize = 1)
    @Column(name = "booking_id")
    private Long id;

    @NotNull @Positive
    @Column(name = "customer_id", nullable = false)
    private Long customerId;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    private Customer customer;

    @NotNull @Positive
    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", insertable = false, updatable = false)
    private Vehicle vehicle;

    @Positive
    @Column(name = "technician_id")
    private Long technicianId;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "technician_id", insertable = false, updatable = false)
    private Technician technician;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(name = "booking_date", nullable = false)
    private LocalDateTime bookingDate;

    @NotBlank @Size(max = 80)
    @Column(name = "service_type", nullable = false, length = 80)
    private String serviceType;

    @Size(max = 500)
    @Column(name = "customer_notes", length = 500)
    private String customerNotes;

    @NotBlank
    @Pattern(regexp = "PENDING|CONFIRMED|IN_PROGRESS|COMPLETED|CANCELLED")
    @Column(name = "status", nullable = false, length = 20)
    private String status = "PENDING";

    @NotNull @DecimalMin("0.00")
    @Column(name = "estimated_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedCost = BigDecimal.ZERO;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public Long getTechnicianId() { return technicianId; }
    public void setTechnicianId(Long technicianId) { this.technicianId = technicianId; }
    public Technician getTechnician() { return technician; }
    public void setTechnician(Technician technician) { this.technician = technician; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public String getCustomerNotes() { return customerNotes; }
    public void setCustomerNotes(String customerNotes) { this.customerNotes = customerNotes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }
}
