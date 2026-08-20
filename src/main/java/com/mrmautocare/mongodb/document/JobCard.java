package com.mrmautocare.mongodb.document;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "job_cards")
public class JobCard {
    @Id
    private String id;
    @NotNull @Positive
    private Long vehicleId;
    @NotNull @Positive @Indexed(name = "uq_job_card_booking", unique = true)
    private Long bookingId;
    @NotBlank @Size(max = 160)
    private String title;
    private List<String> reportedIssues = new ArrayList<>();
    private List<String> workPerformed = new ArrayList<>();
    private List<@Valid JobCardPart> parts = new ArrayList<>();
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal partsTotal = BigDecimal.ZERO;
    @NotBlank @Pattern(regexp = "OPEN|IN_PROGRESS|WAITING_FOR_PARTS|COMPLETED|CANCELLED")
    private String status = "OPEN";
    @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime openedAt = LocalDateTime.now();
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime completedAt;
    private LocalDateTime updatedAt = LocalDateTime.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id == null || id.isBlank() ? null : id; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<String> getReportedIssues() { return reportedIssues; }
    public void setReportedIssues(List<String> reportedIssues) { this.reportedIssues = reportedIssues == null ? new ArrayList<>() : reportedIssues; }
    public List<String> getWorkPerformed() { return workPerformed; }
    public void setWorkPerformed(List<String> workPerformed) { this.workPerformed = workPerformed == null ? new ArrayList<>() : workPerformed; }
    public List<JobCardPart> getParts() { return parts; }
    public void setParts(List<JobCardPart> parts) { this.parts = parts == null ? new ArrayList<>() : parts; }
    public BigDecimal getPartsTotal() { return partsTotal; }
    public void setPartsTotal(BigDecimal partsTotal) { this.partsTotal = partsTotal == null ? BigDecimal.ZERO : partsTotal; }
    public void calculatePartsTotal() {
        parts.forEach(JobCardPart::calculateLineTotal);
        partsTotal = parts.stream().map(JobCardPart::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getOpenedAt() { return openedAt; }
    public void setOpenedAt(LocalDateTime openedAt) { this.openedAt = openedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
