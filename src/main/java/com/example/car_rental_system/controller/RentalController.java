/* FILE: src/main/java/com/example/car_rental_system/controller/RentalController.java */

package com.example.car_rental_system.controller;

import com.example.car_rental_system.dto.RentalDTO;
import com.example.car_rental_system.model.Rental;
import com.example.car_rental_system.service.RentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rentals")
@CrossOrigin(origins = "http://localhost:3000")
public class RentalController {

    @Autowired
    private RentalService rentalService;

    // --- POST /api/rentals (CREATE BOOKING) ---
    @PostMapping
    public ResponseEntity<?> createRental(@RequestBody RentalDTO.CreateRentalRequest rentalDTO) {
        try {
            // Call the service to create the rental
            Rental newRental = rentalService.createRental(rentalDTO);
            // Convert the saved entity to a DTO for a clean response
            RentalDTO.RentalResponse response = rentalService.convertToDTO(newRental);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to process rental request.");
        }
    }

    // --- GET /api/rentals/user/{userId}/active ---
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<List<RentalDTO.RentalResponse>> getActiveRentals(@PathVariable Long userId) {
        // Get the list of DTOs from the service
        List<RentalDTO.RentalResponse> rentals = rentalService.getActiveRentalsByUserId(userId);
        return ResponseEntity.ok(rentals);
    }

    // --- GET /api/rentals/user/{userId}/history ---
    @GetMapping("/user/{userId}/history")
    public ResponseEntity<List<RentalDTO.RentalResponse>> getRentalHistory(@PathVariable Long userId) {
        // Get the list of DTOs from the service
        List<RentalDTO.RentalResponse> rentals = rentalService.getRentalHistoryByUserId(userId);
        return ResponseEntity.ok(rentals);
    }

    // --- Admin Endpoints ---

    // GET /api/rentals (Get all rentals for Admin)
    @GetMapping
    public ResponseEntity<List<RentalDTO.RentalResponse>> getAllRentals() {
        // Get the list of DTOs from the service
        List<RentalDTO.RentalResponse> rentals = rentalService.getAllRentals();
        return ResponseEntity.ok(rentals);
    }

    // --- cancelRental endpoint (User) ---
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancelRentalRequest(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            String upiIdForRefund = payload.get("upiIdForRefund");
            Rental updatedRental = rentalService.requestCancel(id, upiIdForRefund);
            return ResponseEntity.ok(rentalService.convertToDTO(updatedRental));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // --- approveRental endpoint (Admin) ---
    @PatchMapping("/{id}/approve")
    public ResponseEntity<?> approveRental(@PathVariable Long id) {
        try {
            Rental updatedRental = rentalService.approveRental(id);
            return ResponseEntity.ok(rentalService.convertToDTO(updatedRental));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // --- rejectRental endpoint (Admin) ---
    @PatchMapping("/{id}/reject")
    public ResponseEntity<?> rejectRental(@PathVariable Long id) {
        try {
            Rental updatedRental = rentalService.rejectRental(id);
            return ResponseEntity.ok(rentalService.convertToDTO(updatedRental));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // --- confirmRefund endpoint (Admin) ---
    @PatchMapping("/{id}/confirm-refund")
    public ResponseEntity<?> confirmRefund(@PathVariable Long id) {
        try {
            Rental updatedRental = rentalService.confirmRefund(id);
            return ResponseEntity.ok(rentalService.convertToDTO(updatedRental));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // --- startTrip endpoint (Admin) ---
    @PatchMapping("/{id}/start")
    public ResponseEntity<?> startTrip(@PathVariable Long id, @RequestParam Integer initialOdometer) {
        try {
            Rental updatedRental = rentalService.startTrip(id, initialOdometer);
            return ResponseEntity.ok(rentalService.convertToDTO(updatedRental));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // --- endTrip endpoint (Admin) ---
    @PatchMapping("/{id}/end")
    public ResponseEntity<?> endTrip(@PathVariable Long id, @RequestParam Integer finalOdometer) {
        try {
            Rental updatedRental = rentalService.endTrip(id, finalOdometer);
            return ResponseEntity.ok(rentalService.convertToDTO(updatedRental));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}