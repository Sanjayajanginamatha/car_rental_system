/* FILE: src/main/java/com/example/car_rental_system/model/Payment.java */

package com.example.car_rental_system.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data // This annotation from Lombok creates all your getters/setters
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- THIS IS THE FIX ---
    // @ManyToOne tells Hibernate that MANY payments can belong to ONE rental.
    // This will create a non-unique foreign key.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rental_id", nullable = false)
    private Rental rental;
    // --- END OF FIX ---

    @Column(nullable = false)
    private String paymentType; // "DEPOSIT", "FINAL_SETTLEMENT", "REFUND"

    private String customerName;
    private String upiId;

    @Column(unique = true) // Transaction ID should be unique
    private String transactionId;

    private double amount;
    private String remarks;

    private String status = "PENDING_VERIFICATION"; // PENDING_VERIFICATION / CONFIRMED / FAILED
    private LocalDateTime paymentDate = LocalDateTime.now();

    // Getters/Setters (Lombok @Data handles this, but I'll add them just in case)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Rental getRental() { return rental; }
    public void setRental(Rental rental) { this.rental = rental; }
    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
}