/* FILE: src/main/java/com/example/car_rental_system/service/UserService.java */

package com.example.car_rental_system.service;

import com.example.car_rental_system.model.User;
import com.example.car_rental_system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    // --- YOUR EXISTING LOGIN METHOD (CORRECTLY INCLUDED) ---
    public Map<String, Object> login(String email, String password) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        Map<String, Object> response = new HashMap<>();

        if (optionalUser.isEmpty()) {
            response.put("status", "FAILED");
            response.put("message", "Email not found");
            return response;
        }

        User user = optionalUser.get();

        if (!user.getPassword().equals(password)) {
            response.put("status", "FAILED");
            response.put("message", "Incorrect password");
            return response;
        }

        // Success response
        response.put("status", "SUCCESS");
        response.put("role", user.getRole());
        response.put("name", user.getName());
        response.put("id", user.getId());

        // --- ADD ALL USER DETAILS TO RESPONSE ---
        // This will update localStorage on the frontend
        response.put("phone", user.getPhone());
        response.put("drivingLicenseNumber", user.getDrivingLicenseNumber());
        response.put("licenseExpiryDate", user.getLicenseExpiryDate() != null ? user.getLicenseExpiryDate().toString() : null);
        // ------------------------------------------

        return response;
    }

    // --- THE NEW METHOD FOR PROFILE EDITS ---
    @Transactional
    public User updateUserProfile(Long userId, Map<String, String> updates) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update fields if they are provided in the request
        if (updates.containsKey("name")) {
            user.setName(updates.get("name"));
        }
        if (updates.containsKey("phone")) {
            user.setPhone(updates.get("phone"));
        }
        if (updates.containsKey("drivingLicenseNumber")) {
            user.setDrivingLicenseNumber(updates.get("drivingLicenseNumber"));
        }
        if (updates.containsKey("licenseExpiryDate")) {
            String expiryDate = updates.get("licenseExpiryDate");
            if (expiryDate == null || expiryDate.isEmpty() || expiryDate.equals("null")) {
                user.setLicenseExpiryDate(null);
            } else {
                user.setLicenseExpiryDate(LocalDate.parse(expiryDate)); // Converts String to LocalDate
            }
        }

        return userRepository.save(user);
    }
}