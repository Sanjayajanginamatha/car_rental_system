/* FILE: src/main/java/com/example/car_rental_system/service/RentalService.java */

package com.example.car_rental_system.service;

import com.example.car_rental_system.dto.RentalDTO;
import com.example.car_rental_system.model.Car;
import com.example.car_rental_system.model.Payment;
import com.example.car_rental_system.model.Rental;
import com.example.car_rental_system.model.User;
import com.example.car_rental_system.repository.CarRepository;
import com.example.car_rental_system.repository.PaymentRepository;
import com.example.car_rental_system.repository.RentalRepository;
import com.example.car_rental_system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final PaymentRepository paymentRepository;

    private static final double KM_DEPOSIT_AMOUNT = 1000.00;
    private static final double KM_MINIMUM_CHARGE = 500.00;


    public RentalService(RentalRepository rentalRepository, UserRepository userRepository,
                         CarRepository carRepository, PaymentRepository paymentRepository) {
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.paymentRepository = paymentRepository;
    }

    // --- Core Rental Logic ---
    @Transactional
    public Rental createRental(RentalDTO.CreateRentalRequest dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found."));
        Car car = carRepository.findById(dto.getCarId())
                .orElseThrow(() -> new RuntimeException("Car not found."));

        Rental rental = new Rental();
        rental.setUser(user);
        rental.setCar(car);
        rental.setRentalType(dto.getRentalType());
        rental.setStatus("PENDING");

        if ("PER_DAY".equals(dto.getRentalType())) {
            if (dto.getStartDate() == null || dto.getEndDate() == null) {
                throw new RuntimeException("Start date and end date are required for 'Per Day' booking.");
            }
            if (dto.getStartDate().isAfter(dto.getEndDate())) {
                throw new RuntimeException("Start date cannot be after end date.");
            }
            List<Rental> overlappingRentals = rentalRepository.findOverlappingDayRentals(car, dto.getStartDate(), dto.getEndDate());
            if (!overlappingRentals.isEmpty()) {
                throw new RuntimeException("Car is not available for the selected dates.");
            }

            long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
            double calculatedPrice = car.getPricePerDay() * days;

            rental.setStartDate(dto.getStartDate());
            rental.setEndDate(dto.getEndDate());
            rental.setBookingPrice(calculatedPrice);
            rental.setTotalBill(calculatedPrice); // For Per Day, totalBill is the same as bookingPrice

        } else if ("PER_KILOMETER".equals(dto.getRentalType())) {
            rental.setBookingPrice(KM_DEPOSIT_AMOUNT); // User pays the fixed deposit

        } else {
            throw new RuntimeException("Invalid rental type.");
        }

        return rentalRepository.save(rental);
    }

    // --- Get Rentals for User ---
    @Transactional(readOnly = true)
    public List<RentalDTO.RentalResponse> getActiveRentalsByUserId(Long userId) {
        // Active now includes all states that are not final
        List<Rental> rentals = rentalRepository.findByUserIdAndStatusIn(userId,
                List.of("PENDING", "CONFIRMED", "PAYMENT_PENDING", "REFUND_PENDING", "IN_PROGRESS", "PAYMENT_DUE", "REFUND_DUE")
        );
        return rentals.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RentalDTO.RentalResponse> getRentalHistoryByUserId(Long userId) {
        List<Rental> rentals = rentalRepository.findByUserIdAndStatusIn(userId,
                List.of("COMPLETED", "CANCELLED")
        );
        return rentals.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    // --- Get Rentals for Admin ---
    @Transactional(readOnly = true)
    public List<RentalDTO.RentalResponse> getAllRentals() {
        List<Rental> rentals = rentalRepository.findAll();
        return rentals.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    // --- Admin & User Actions ---

    // USER action
    @Transactional
    public Rental requestCancel(Long rentalId, String upiIdForRefund) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new RuntimeException("Rental not found"));
        if (upiIdForRefund == null || upiIdForRefund.isBlank()) {
            throw new RuntimeException("UPI ID is required to process a refund.");
        }
        if (!"CONFIRMED".equals(rental.getStatus())) {
            throw new RuntimeException("Only CONFIRMED bookings can be cancelled.");
        }
        rental.setStatus("REFUND_PENDING");
        rental.setUpiIdForRefund(upiIdForRefund);
        return rentalRepository.save(rental);
    }

    // ADMIN action
    @Transactional
    public Rental approveRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId).orElseThrow(() -> new RuntimeException("Rental not found"));
        if (!"PAYMENT_PENDING".equals(rental.getStatus())) { throw new RuntimeException("Rental is not awaiting payment verification."); }

        // Find the payment and mark it as CONFIRMED
        Payment payment = paymentRepository.findByRentalId(rentalId).stream()
                .filter(p -> p.getStatus().equals("PENDING_VERIFICATION"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No pending payment found to approve."));

        payment.setStatus("CONFIRMED");
        paymentRepository.save(payment);

        // Update rental status based on payment type
        if ("DEPOSIT".equals(payment.getPaymentType())) {
            rental.setStatus("CONFIRMED");
        } else if ("FINAL_SETTLEMENT".equals(payment.getPaymentType())) {
            rental.setStatus("COMPLETED");
        }

        return rentalRepository.save(rental);
    }

    // ADMIN action
    @Transactional
    public Rental rejectRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId).orElseThrow(() -> new RuntimeException("Rental not found"));
        if (!"PAYMENT_PENDING".equals(rental.getStatus())) { throw new RuntimeException("Rental is not awaiting payment verification."); }

        // Find the payment and mark it as FAILED
        Payment payment = paymentRepository.findByRentalId(rentalId).stream()
                .filter(p -> p.getStatus().equals("PENDING_VERIFICATION"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No pending payment found to reject."));

        payment.setStatus("FAILED");
        paymentRepository.save(payment);

        // Revert rental status
        if ("DEPOSIT".equals(payment.getPaymentType())) {
            rental.setStatus("PENDING"); // Back to awaiting payment
        } else if ("FINAL_SETTLEMENT".equals(payment.getPaymentType())) {
            rental.setStatus("PAYMENT_DUE"); // Back to awaiting final payment
        }

        return rentalRepository.save(rental);
    }

    // ADMIN action
    @Transactional
    public Rental confirmRefund(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId).orElseThrow(() -> new RuntimeException("Rental not found"));
        if (!"REFUND_PENDING".equals(rental.getStatus()) && !"REFUND_DUE".equals(rental.getStatus())) {
            throw new RuntimeException("Rental is not awaiting a refund.");
        }

        // Create a refund payment record
        Payment refundPayment = new Payment();
        refundPayment.setRental(rental);
        refundPayment.setPaymentType("REFUND");
        refundPayment.setStatus("CONFIRMED"); // Admin confirmed it

        double refundAmount = 0.0;
        if(rental.getStatus().equals("REFUND_DUE")) {
            refundAmount = rental.getFinalAmountDue(); // This will be negative
            rental.setStatus("COMPLETED");
        } else { // REFUND_PENDING
            refundAmount = -rental.getBookingPrice(); // Full refund
            rental.setStatus("CANCELLED");
        }

        refundPayment.setAmount(refundAmount);
        refundPayment.setTransactionId("REFUND-" + rentalId + "-" + System.currentTimeMillis()); // Admin's manual TXN ID
        paymentRepository.save(refundPayment);

        return rentalRepository.save(rental);
    }

    // ADMIN action: Car is picked up
    @Transactional
    public Rental startTrip(Long rentalId, Integer initialOdometer) {
        Rental rental = rentalRepository.findById(rentalId).orElseThrow(() -> new RuntimeException("Rental not found"));
        if (!"CONFIRMED".equals(rental.getStatus())) { throw new RuntimeException("Rental must be confirmed to start trip."); }
        if (!"PER_KILOMETER".equals(rental.getRentalType())) { throw new RuntimeException("This is not a 'Per Kilometer' rental."); }
        if (initialOdometer == null || initialOdometer < 0) { throw new RuntimeException("Invalid initial odometer reading."); }

        rental.setInitialOdometer(initialOdometer);
        rental.setStartDate(LocalDate.now());
        rental.setStatus("IN_PROGRESS");
        return rentalRepository.save(rental);
    }

    // ADMIN action: Car is returned (Handles BOTH flows)
    @Transactional
    public Rental endTrip(Long rentalId, Integer finalOdometer) {
        Rental rental = rentalRepository.findById(rentalId).orElseThrow(() -> new RuntimeException("Rental not found"));
        Car car = rental.getCar();

        if ("PER_DAY".equals(rental.getRentalType())) {
            // This is a "Per Day" booking being returned
            if (!"CONFIRMED".equals(rental.getStatus())) { throw new RuntimeException("Rental must be confirmed."); }
            rental.setStatus("COMPLETED");
            rental.setEndDate(LocalDate.now()); // Set actual return date

        } else if ("PER_KILOMETER".equals(rental.getRentalType())) {
            // This is a "Per Kilometer" booking being returned
            if (!"IN_PROGRESS".equals(rental.getStatus())) { throw new RuntimeException("Trip is not in progress."); }
            if (finalOdometer == null || rental.getInitialOdometer() == null || finalOdometer < rental.getInitialOdometer()) {
                throw new RuntimeException("Final odometer reading must be greater than initial reading.");
            }
            if (car == null || car.getPricePerKm() == null) { throw new RuntimeException("Car data or Price/Km is missing."); }

            int totalKmDriven = finalOdometer - rental.getInitialOdometer();
            double kmCharge = totalKmDriven * car.getPricePerKm();
            double totalBill = Math.max(kmCharge, KM_MINIMUM_CHARGE);
            double finalAmountDue = totalBill - rental.getBookingPrice();

            rental.setFinalOdometer(finalOdometer);
            rental.setTotalKmDriven(totalKmDriven);
            rental.setKmCharge(kmCharge);
            rental.setTotalBill(totalBill);
            rental.setFinalAmountDue(finalAmountDue);
            rental.setEndDate(LocalDate.now());

            // SET THE NEW STATUS BASED ON FINAL BILL
            if (finalAmountDue == 0) {
                rental.setStatus("COMPLETED");
            } else if (finalAmountDue > 0) {
                rental.setStatus("PAYMENT_DUE"); // User must pay extra
            } else {
                rental.setStatus("REFUND_DUE"); // User must be refunded
            }

        } else {
            throw new RuntimeException("Invalid rental type for completion.");
        }

        return rentalRepository.save(rental);
    }

    // --- Helper Method (Public) ---
    @Transactional(readOnly = true)
    public RentalDTO.RentalResponse convertToDTO(Rental rental) {

        List<Payment> payments = paymentRepository.findByRentalId(rental.getId());

        // Find the specific deposit TXN ID
        String transactionId = payments.stream()
                .filter(p -> "DEPOSIT".equals(p.getPaymentType()))
                .map(Payment::getTransactionId)
                .findFirst()
                .orElse(null);

        String carBrand = (rental.getCar() != null) ? rental.getCar().getBrand() : "Unknown Car";
        String carModel = (rental.getCar() != null) ? rental.getCar().getModel() : "";

        return new RentalDTO.RentalResponse(
                rental.getId(),
                carBrand,
                carModel,
                rental.getRentalType(),
                rental.getStatus(),
                rental.getStartDate(),
                rental.getEndDate(),
                rental.getBookingPrice(),
                transactionId,
                rental.getInitialOdometer(),
                rental.getFinalOdometer(),
                rental.getTotalKmDriven(),
                rental.getKmCharge(),
                rental.getTotalBill(),
                rental.getFinalAmountDue(),
                rental.getUpiIdForRefund()
        );
    }
}