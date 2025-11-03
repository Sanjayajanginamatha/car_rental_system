/* FILE: src/main/java/com/example/car_rental_system/service/AuthService.java */

package com.example.car_rental_system.service;

import com.example.car_rental_system.dto.LoginDTO;
import com.example.car_rental_system.dto.RegisterDTO;
import com.example.car_rental_system.dto.ResetPasswordDTO;
import com.example.car_rental_system.model.User;
import com.example.car_rental_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    // @Autowired
    // private PasswordEncoder passwordEncoder;

    public User login(LoginDTO loginDTO) {
        User user = userRepository.findByEmail(loginDTO.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getPassword().equals(loginDTO.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        return user;
    }

    public User register(RegisterDTO registerDTO) {
        // Check 1: Email
        if (userRepository.existsByEmail(registerDTO.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }

        // --- THIS IS THE FIX ---
        // Check 2: Driving License
        // We only check if the DL number is not empty
        if (registerDTO.getDrivingLicenseNumber() != null && !registerDTO.getDrivingLicenseNumber().isEmpty()) {
            if (userRepository.existsByDrivingLicenseNumber(registerDTO.getDrivingLicenseNumber())) {
                throw new RuntimeException("This Driving License is already registered to another account.");
            }
        }
        // --- END OF FIX ---

        User user = new User();
        user.setName(registerDTO.getName());
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        user.setDrivingLicenseNumber(registerDTO.getDrivingLicenseNumber());
        user.setLicenseExpiryDate(registerDTO.getLicenseExpiryDate());

        user.setPassword(registerDTO.getPassword()); // Should be encoded
        user.setRole(registerDTO.getRole() != null ? registerDTO.getRole() : "USER");

        return userRepository.save(user);
    }

    public boolean resetPassword(ResetPasswordDTO resetPasswordDTO) {
        if (!resetPasswordDTO.getNewPassword().equals(resetPasswordDTO.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        User user = userRepository.findByEmail(resetPasswordDTO.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(resetPasswordDTO.getNewPassword());
        userRepository.save(user);
        return true;
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
}