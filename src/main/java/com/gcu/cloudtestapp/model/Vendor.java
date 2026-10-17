package com.gcu.cloudtestapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * A supplier the company buys from. Maps to the VENDORS table.
 */
@Entity
@Table(name = "vendors")
public class Vendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vendor_id")
    private Long id;

    @NotBlank(message = "Vendor name is required")
    @Size(max = 100, message = "Vendor name must be 100 characters or less")
    @Column(name = "vendor_name", nullable = false, length = 100)
    private String name;

    @Size(max = 100, message = "Contact name must be 100 characters or less")
    @Column(name = "contact_name", length = 100)
    private String contactName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 120)
    @Column(name = "email", nullable = false, length = 120)
    private String email;

    @Size(max = 20, message = "Phone must be 20 characters or less")
    @Column(name = "phone", length = 20)
    private String phone;

    @Size(max = 60)
    @Column(name = "city", length = 60)
    private String city;

    @Size(max = 2, message = "Use the 2-letter state code")
    @Column(name = "state", length = 2)
    private String state;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Vendor() {
    }

    public Vendor(String name, String contactName, String email, String phone, String city, String state) {
        this.name = name;
        this.contactName = contactName;
        this.email = email;
        this.phone = phone;
        this.city = city;
        this.state = state;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Vendor{id=" + id + ", name='" + name + "'}";
    }
}
