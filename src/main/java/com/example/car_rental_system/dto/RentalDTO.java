/* FILE: src/main/java/com/example/car_rental_system/dto/RentalDTO.java */

package com.example.car_rental_system.dto;

import java.time.LocalDate;

public class RentalDTO {

    // DTO for receiving booking data from the frontend
    public static class CreateRentalRequest {
        private Long userId;
        private Long carId;
        private String rentalType; // "PER_DAY" or "PER_KILOMETER"
        private LocalDate startDate;
        private LocalDate endDate;
        private double bookingPrice;

        // Getters/Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public Long getCarId() { return carId; }
        public void setCarId(Long carId) { this.carId = carId; }
        public String getRentalType() { return rentalType; }
        public void setRentalType(String rentalType) { this.rentalType = rentalType; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public double getBookingPrice() { return bookingPrice; }
        public void setBookingPrice(double bookingPrice) { this.bookingPrice = bookingPrice; }
    }

    // DTO for sending booking details back to the frontend
    public static class RentalResponse {
        private Long id;
        private String carBrand;
        private String carModel;
        private String rentalType; // Changed from rentalFlow
        private String status;
        private LocalDate startDate;
        private LocalDate endDate;
        private double bookingPrice;
        private String transactionId;

        private Integer initialOdometer;
        private Integer finalOdometer;
        private Integer totalKmDriven;
        private Double kmCharge;
        private Double totalBill;
        private Double finalAmountDue;
        private String upiIdForRefund;

        // Constructor with all fields
        public RentalResponse(Long id, String carBrand, String carModel, String rentalType, String status,
                              LocalDate startDate, LocalDate endDate, double bookingPrice, String transactionId,
                              Integer initialOdometer, Integer finalOdometer, Integer totalKmDriven,
                              Double kmCharge, Double totalBill, Double finalAmountDue, String upiIdForRefund) {
            this.id = id;
            this.carBrand = carBrand;
            this.carModel = carModel;
            this.rentalType = rentalType; // Changed from rentalFlow
            this.status = status;
            this.startDate = startDate;
            this.endDate = endDate;
            this.bookingPrice = bookingPrice;
            this.transactionId = transactionId;
            this.initialOdometer = initialOdometer;
            this.finalOdometer = finalOdometer;
            this.totalKmDriven = totalKmDriven;
            this.kmCharge = kmCharge;
            this.totalBill = totalBill;
            this.finalAmountDue = finalAmountDue;
            this.upiIdForRefund = upiIdForRefund;
        }

        // Getters/Setters
        public Long getId() { return id; }
        public String getCarBrand() { return carBrand; }
        public String getCarModel() { return carModel; }
        public String getRentalType() { return rentalType; } // Changed from rentalFlow
        public String getStatus() { return status; }
        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
        public double getBookingPrice() { return bookingPrice; }
        public String getTransactionId() { return transactionId; }
        public Integer getInitialOdometer() { return initialOdometer; }
        public Integer getFinalOdometer() { return finalOdometer; }
        public Integer getTotalKmDriven() { return totalKmDriven; }
        public Double getKmCharge() { return kmCharge; }
        public Double getTotalBill() { return totalBill; }
        public Double getFinalAmountDue() { return finalAmountDue; }
        public String getUpiIdForRefund() { return upiIdForRefund; }
    }
}