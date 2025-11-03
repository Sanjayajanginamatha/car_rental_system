/* FILE: src/main/java/com/example/car_rental_system/controller/PaymentController.java */

package com.example.car_rental_system.controller;

import com.example.car_rental_system.model.Payment;
import com.example.car_rental_system.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // --- THIS IS THE FIX ---
    @PostMapping("/upload")
    public ResponseEntity<?> uploadPayment(
            @RequestBody Payment payment,
            @RequestParam Long rentalId,
            @RequestParam String paymentType // <-- 1. Add this parameter
    ) {
        try {
            // 2. Pass all 3 arguments to the service
            Payment savedPayment = paymentService.savePayment(payment, rentalId, paymentType);
            return ResponseEntity.status(HttpStatus.CREATED).body("Payment proof submitted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    // --- END OF FIX ---

    @GetMapping("/{txId}")
    public Payment findPayment(@PathVariable String txId) {
        return paymentService.getPaymentByTransaction(txId);
    }
}