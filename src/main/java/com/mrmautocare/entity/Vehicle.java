package com.mrmautocare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "VEHICLE")
public class Vehicle extends BaseOracleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "vehicle_seq")
    @SequenceGenerator(name = "vehicle_seq", sequenceName = "SEQ_VEHICLE", allocationSize = 1)
    @Column(name = "vehicle_id")
    private Long id;

    @NotNull
    @Positive
    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    private Customer customer;

    @NotBlank
    @Size(max = 30)
    @Column(name = "registration_no", nullable = false, unique = true, length = 30)
    private String registrationNo;

    @Size(max = 40)
    @Column(name = "vin", unique = true, length = 40)
    private String vin;

    @NotBlank @Size(max = 60)
    @Column(name = "make", nullable = false, length = 60)
    private String make;

    @NotBlank @Size(max = 80)
    @Column(name = "model_name", nullable = false, length = 80)
    private String modelName;

    @NotNull @Min(1900) @Max(2100)
    @Column(name = "manufacture_year", nullable = false)
    private Integer manufactureYear;

    @NotBlank @Size(max = 20)
    @Column(name = "fuel_type", nullable = false, length = 20)
    private String fuelType = "PETROL";

    @NotNull @PositiveOrZero
    @Column(name = "mileage", nullable = false)
    private Long mileage = 0L;

    public String getDisplayName() { return registrationNo + " - " + make + " " + modelName; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo == null ? null : registrationNo.toUpperCase(); }
    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin == null || vin.isBlank() ? null : vin.toUpperCase(); }
    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public Integer getManufactureYear() { return manufactureYear; }
    public void setManufactureYear(Integer manufactureYear) { this.manufactureYear = manufactureYear; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public Long getMileage() { return mileage; }
    public void setMileage(Long mileage) { this.mileage = mileage; }
}
