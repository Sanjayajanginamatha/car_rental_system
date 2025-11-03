/* FILE: src/main/java/com/example/car_rental_system/repository/UserRepository.java */

package com.example.car_rental_system.repository;

import com.example.car_rental_system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email
    Optional<User> findByEmail(String email);

    // Check if email exists
    boolean existsByEmail(String email);

    // --- ADD THIS NEW METHOD ---
    // This will check the database for the DL number
    boolean existsByDrivingLicenseNumber(String drivingLicenseNumber);
}