/* FILE: src/main/java/com/example/car_rental_system/repository/RentalRepository.java */

package com.example.car_rental_system.repository;

import com.example.car_rental_system.model.Car;
import com.example.car_rental_system.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    // Find all rentals for a user that are in an "active" state
    List<Rental> findByUserIdAndStatusIn(Long userId, List<String> statuses);

    // *** THIS IS THE FIX ***
    // Checks for date overlap ONLY for PER_DAY rentals
    @Query("SELECT r FROM Rental r WHERE r.car = :car " +
            "AND r.rentalType = 'PER_DAY' " +  // <-- This now matches your DB column
            "AND r.status IN ('CONFIRMED', 'PAYMENT_PENDING', 'PENDING') " +
            "AND ( (r.startDate BETWEEN :start AND :end) OR (r.endDate BETWEEN :start AND :end) " +
            "OR (:start BETWEEN r.startDate AND r.endDate) )")
    List<Rental> findOverlappingDayRentals(@Param("car") Car car, @Param("start") LocalDate start, @Param("end") LocalDate end);
}