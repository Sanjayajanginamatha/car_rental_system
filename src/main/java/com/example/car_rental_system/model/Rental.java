/* FILE: src/main/java/com/example/car_rental_system/model/Rental.java */

package com.example.car_rental_system.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "rentals")
public class Rental {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rental_type", nullable = false)
    private String rentalType; // "PER_DAY" or "PER_KILOMETER"

    @Column(name = "status", nullable = false)
    private String status; // PENDING, PAYMENT_PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED, REFUND_PENDING, PAYMENT_DUE, REFUND_DUE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id")
    private Car car;

    // --- A Rental can have multiple payments (Deposit, Final, Refund) ---
    @OneToMany(mappedBy = "rental", cascade = CascadeType.ALL)
    @JsonIgnore // Prevent infinite loops
    private List<Payment> payments;
    // -----------------------------------------------------------------

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    // This maps to your 'total_price' column and holds the initial price/deposit
    @Column(name = "total_price", nullable = false)
    private double bookingPrice;

    // --- All the other fields for KM tracking ---
    @Column(name = "initial_odometer")
    private Integer initialOdometer;
    @Column(name = "final_odometer")
    private Integer finalOdometer;
    @Column(name = "total_km_driven")
    private Integer totalKmDriven;
    @Column(name = "km_charge")
    private Double kmCharge;
    @Column(name = "total_bill")
    private Double totalBill;
    @Column(name = "final_amount_due")
    private Double finalAmountDue;
    @Column(name = "upi_id_for_refund")
    private String upiIdForRefund;

    // Constructors
    public Rental() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRentalType() { return rentalType; }
    public void setRentalType(String rentalType) { this.rentalType = rentalType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Car getCar() { return car; }
    public void setCar(Car car) { this.car = car; }
    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public double getBookingPrice() { return bookingPrice; }
    public void setBookingPrice(double bookingPrice) { this.bookingPrice = bookingPrice; }
    public Integer getInitialOdometer() { return initialOdometer; }
    public void setInitialOdometer(Integer initialOdometer) { this.initialOdometer = initialOdometer; }
    public Integer getFinalOdometer() { return finalOdometer; }
    public void setFinalOdometer(Integer finalOdometer) { this.finalOdometer = finalOdometer; }
    public Integer getTotalKmDriven() { return totalKmDriven; }
    public void setTotalKmDriven(Integer totalKmDriven) { this.totalKmDriven = totalKmDriven; }
    public Double getKmCharge() { return kmCharge; }
    public void setKmCharge(Double kmCharge) { this.kmCharge = kmCharge; }
    public Double getTotalBill() { return totalBill; }
    public void setTotalBill(Double totalBill) { this.totalBill = totalBill; }
    public Double getFinalAmountDue() { return finalAmountDue; }
    public void setFinalAmountDue(Double finalAmountDue) { this.finalAmountDue = finalAmountDue; }
    public String getUpiIdForRefund() { return upiIdForRefund; }
    public void setUpiIdForRefund(String upiIdForRefund) { this.upiIdForRefund = upiIdForRefund; }
}