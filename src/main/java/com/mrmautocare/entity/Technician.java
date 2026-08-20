package com.mrmautocare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "TECHNICIAN")
public class Technician extends BaseOracleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "technician_seq")
    @SequenceGenerator(name = "technician_seq", sequenceName = "SEQ_TECHNICIAN", allocationSize = 1)
    @Column(name = "technician_id")
    private Long id;

    @NotBlank @Size(max = 30)
    @Column(name = "employee_no", nullable = false, unique = true, length = 30)
    private String employeeNo;

    @NotBlank @Size(max = 120)
    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @NotBlank @Size(max = 30)
    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Email @Size(max = 150)
    @Column(name = "email", length = 150)
    private String email;

    @NotBlank @Size(max = 100)
    @Column(name = "specialization", nullable = false, length = 100)
    private String specialization;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
