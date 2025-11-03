/* FILE: src/main/java/com/example/car_rental_system/dto/RegisterDTO.java */

package com.example.car_rental_system.dto;

import java.time.LocalDate;

// This DTO carries data from the frontend's Register page
public class RegisterDTO {
    private String name;
    private String email;
    private String password;
    private String role;

    // --- ADD THESE NEW FIELDS ---
    private String phone;
    private String drivingLicenseNumber;
    private LocalDate licenseExpiryDate;
    // ------------------------

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    // --- GETTERS/SETTERS FOR NEW FIELDS ---
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDrivingLicenseNumber() { return drivingLicenseNumber; }
    public void setDrivingLicenseNumber(String drivingLicenseNumber) { this.drivingLicenseNumber = drivingLicenseNumber; }
    public LocalDate getLicenseExpiryDate() { return licenseExpiryDate; }
    public void setLicenseExpiryDate(LocalDate licenseExpiryDate) { this.licenseExpiryDate = licenseExpiryDate; }
}