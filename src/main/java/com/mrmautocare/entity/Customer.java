package com.mrmautocare.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "CUSTOMER")
public class Customer extends BaseOracleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "customer_seq")
    @SequenceGenerator(name = "customer_seq", sequenceName = "SEQ_CUSTOMER", allocationSize = 1)
    @Column(name = "customer_id")
    private Long id;

    @NotBlank
    @Size(max = 60)
    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @NotBlank
    @Size(max = 60)
    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @NotBlank
    @Email
    @Size(max = 150)
    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @NotBlank
    @Size(max = 30)
    @Pattern(regexp = "[0-9+()\\-\\s]{7,30}", message = "Enter a valid phone number")
    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Size(max = 250)
    @Column(name = "address_line", length = 250)
    private String addressLine;

    @Size(max = 80)
    @Column(name = "city", length = 80)
    private String city;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getInitials() {
        String first = firstName == null || firstName.isBlank() ? "" : firstName.substring(0, 1);
        String last = lastName == null || lastName.isBlank() ? "" : lastName.substring(0, 1);
        return (first + last).toUpperCase();
    }

    public boolean isProfileComplete() {
        return addressLine != null && !addressLine.isBlank() && city != null && !city.isBlank();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim().toLowerCase(); }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
