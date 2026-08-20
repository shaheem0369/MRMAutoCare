package com.mrmautocare.mongodb.document;

import jakarta.validation.constraints.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "diagnostic_summaries")
@CompoundIndex(name = "ix_diagnostic_vehicle_date", def = "{'vehicleId': 1, 'scanDate': -1}")
public class DiagnosticSummary {
    @Id
    private String id;
    @NotNull @Positive
    private Long vehicleId;
    @NotNull @Positive
    private Long bookingId;
    @Field(targetType = FieldType.OBJECT_ID)
    private String jobCardId;
    @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime scanDate = LocalDateTime.now();
    @NotNull @PositiveOrZero
    private Long odometer = 0L;
    private List<String> diagnosticCodes = new ArrayList<>();
    private List<String> observations = new ArrayList<>();
    private List<String> recommendedActions = new ArrayList<>();
    @NotBlank @Pattern(regexp = "GOOD|ATTENTION|CRITICAL")
    private String healthStatus = "GOOD";
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id == null || id.isBlank() ? null : id; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public String getJobCardId() { return jobCardId; }
    public void setJobCardId(String jobCardId) { this.jobCardId = jobCardId == null || jobCardId.isBlank() ? null : jobCardId; }
    public LocalDateTime getScanDate() { return scanDate; }
    public void setScanDate(LocalDateTime scanDate) { this.scanDate = scanDate; }
    public Long getOdometer() { return odometer; }
    public void setOdometer(Long odometer) { this.odometer = odometer; }
    public List<String> getDiagnosticCodes() { return diagnosticCodes; }
    public void setDiagnosticCodes(List<String> diagnosticCodes) { this.diagnosticCodes = diagnosticCodes == null ? new ArrayList<>() : diagnosticCodes; }
    public List<String> getObservations() { return observations; }
    public void setObservations(List<String> observations) { this.observations = observations == null ? new ArrayList<>() : observations; }
    public List<String> getRecommendedActions() { return recommendedActions; }
    public void setRecommendedActions(List<String> recommendedActions) { this.recommendedActions = recommendedActions == null ? new ArrayList<>() : recommendedActions; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
