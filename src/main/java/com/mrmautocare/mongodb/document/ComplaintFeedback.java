package com.mrmautocare.mongodb.document;

import jakarta.validation.constraints.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "complaints_feedback")
@CompoundIndexes({
        @CompoundIndex(name = "ix_complaint_customer_date", def = "{'customerId': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "ix_complaint_status_type", def = "{'status': 1, 'type': 1}")
})
public class ComplaintFeedback {
    @Id
    private String id;
    @NotNull @Positive
    private Long customerId;
    @Positive
    private Long vehicleId;
    @Positive
    private Long bookingId;
    @NotBlank @Pattern(regexp = "COMPLAINT|FEEDBACK")
    private String type = "COMPLAINT";
    @NotBlank @Size(max = 160)
    private String subject;
    @NotBlank @Size(max = 2000)
    private String message;
    @Min(1) @Max(5)
    private Integer rating;
    @NotBlank @Pattern(regexp = "OPEN|IN_REVIEW|RESOLVED|CLOSED")
    private String status = "OPEN";
    @Size(max = 2000)
    private String resolution;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id == null || id.isBlank() ? null : id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
