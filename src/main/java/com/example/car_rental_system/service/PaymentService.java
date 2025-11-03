/* FILE: src/main/java/com/example/car_rental_system/service/PaymentService.java */

package com.example.car_rental_system.service;

import com.example.car_rental_system.model.Payment;
import com.example.car_rental_system.model.Rental;
import com.example.car_rental_system.repository.PaymentRepository;
import com.example.car_rental_system.repository.RentalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RentalRepository rentalRepository;

    // --- THIS METHOD REQUIRES 3 ARGUMENTS ---
    @Transactional
    public Payment savePayment(Payment payment, Long rentalId, String paymentType) {
        // 1. Find the rental
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new RuntimeException("Rental not found with ID: " + rentalId));

        // 2. Set rental details on the payment
        payment.setRental(rental);
        payment.setPaymentType(paymentType);
        payment.setStatus("PENDING_VERIFICATION");

        // 3. Set amount based on type
        if ("DEPOSIT".equals(paymentType)) {
            payment.setAmount(rental.getBookingPrice());
            rental.setStatus("PAYMENT_PENDING"); // Update rental status
        } else if ("FINAL_SETTLEMENT".equals(paymentType)) {
            payment.setAmount(rental.getFinalAmountDue());
            rental.setStatus("PAYMENT_PENDING"); // Also pending verification
        } else {
            throw new RuntimeException("Invalid payment type.");
        }

        rentalRepository.save(rental);

        // 4. Save the payment
        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public Payment getPaymentByTransaction(String txId) {
        return paymentRepository.findByTransactionId(txId);
    }
}