package com.mrmautocare.mongodb.document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "service_history_logs")
@CompoundIndex(name = "ix_history_vehicle_date", def = "{'vehicleId': 1, 'serviceDate': -1}")
public class ServiceHistoryLog {
    @Id
    private String id;
    @NotNull @Positive
    private Long vehicleId;
    @NotNull @Positive @Indexed(name = "uq_history_booking", unique = true)
    private Long bookingId;
    @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime serviceDate = LocalDateTime.now();
    @NotBlank @Size(max = 500)
    private String summary;
    private List<String> services = new ArrayList<>();
    private List<String> partsUsed = new ArrayList<>();
    @NotNull @PositiveOrZero
    private Long odometer = 0L;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime nextServiceDue;
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id == null || id.isBlank() ? null : id; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public LocalDateTime getServiceDate() { return serviceDate; }
    public void setServiceDate(LocalDateTime serviceDate) { this.serviceDate = serviceDate; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<String> getServices() { return services; }
    public void setServices(List<String> services) { this.services = services == null ? new ArrayList<>() : services; }
    public List<String> getPartsUsed() { return partsUsed; }
    public void setPartsUsed(List<String> partsUsed) { this.partsUsed = partsUsed == null ? new ArrayList<>() : partsUsed; }
    public Long getOdometer() { return odometer; }
    public void setOdometer(Long odometer) { this.odometer = odometer; }
    public LocalDateTime getNextServiceDue() { return nextServiceDue; }
    public void setNextServiceDue(LocalDateTime nextServiceDue) { this.nextServiceDue = nextServiceDue; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
