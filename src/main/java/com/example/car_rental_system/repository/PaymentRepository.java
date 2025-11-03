/* FILE: src/main/java/com/example/car_rental_system/repository/PaymentRepository.java */

package com.example.car_rental_system.repository;

import com.example.car_rental_system.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Payment findByTransactionId(String transactionId);

    // Find all payments associated with a specific rental
    List<Payment> findByRentalId(Long rentalId);
}