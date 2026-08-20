package com.mrmautocare.mongodb.document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Document(collection = "technician_notes")
@CompoundIndex(name = "ix_note_job_card_date", def = "{'jobCardId': 1, 'createdAt': -1}")
public class TechnicianNote {
    @Id
    private String id;
    @NotBlank
    @Field(targetType = FieldType.OBJECT_ID)
    private String jobCardId;
    @NotNull @Positive
    private Long technicianId;
    @NotBlank @Size(max = 2000)
    private String note;
    @NotBlank @Pattern(regexp = "INSPECTION|REPAIR|TEST|RECOMMENDATION|GENERAL")
    private String category = "GENERAL";
    private boolean privateNote;
    @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id == null || id.isBlank() ? null : id; }
    public String getJobCardId() { return jobCardId; }
    public void setJobCardId(String jobCardId) { this.jobCardId = jobCardId; }
    public Long getTechnicianId() { return technicianId; }
    public void setTechnicianId(Long technicianId) { this.technicianId = technicianId; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public boolean isPrivateNote() { return privateNote; }
    public void setPrivateNote(boolean privateNote) { this.privateNote = privateNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
