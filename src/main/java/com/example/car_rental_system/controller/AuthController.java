package com.example.car_rental_system.controller;

import com.example.car_rental_system.dto.*;
import com.example.car_rental_system.model.User;
import com.example.car_rental_system.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO) {
        try {
            System.out.println("Login attempt for email: " + loginDTO.getEmail());
            User user = authService.login(loginDTO);
            if (user != null) {
                System.out.println("Login successful for: " + user.getEmail());
                return ResponseEntity.ok(user);
            } else {
                System.out.println("Login failed - Invalid credentials");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid email or password");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Login failed: " + e.getMessage());
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterDTO registerDTO) {
        try {
            System.out.println("Registration attempt for email: " + registerDTO.getEmail());
            User newUser = authService.register(registerDTO);
            System.out.println("Registration successful for: " + newUser.getEmail());
            return ResponseEntity.status(HttpStatus.CREATED).body(newUser);
        } catch (RuntimeException e) {
            e.printStackTrace();
            System.out.println("Registration failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Registration failed: " + e.getMessage());
        }
    }

    // ✅ FIXED: Return consistent JSON response
    @PostMapping("/forgot-password/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestBody EmailDTO emailDTO) {
        try {
            System.out.println("Email verification for: " + emailDTO.getEmail());
            boolean exists = authService.emailExists(emailDTO.getEmail());

            // ✅ Return JSON with exists field
            Map<String, Boolean> response = new HashMap<>();
            response.put("exists", exists);

            System.out.println("Email exists: " + exists);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Verification failed: " + e.getMessage());
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordDTO resetPasswordDTO) {
        try {
            System.out.println("Password reset attempt for: " + resetPasswordDTO.getEmail());
            boolean success = authService.resetPassword(resetPasswordDTO);
            if (success) {
                System.out.println("Password reset successful");
                return ResponseEntity.ok("Password reset successful");
            } else {
                System.out.println("Password reset failed - User not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("User not found");
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Password reset failed: " + e.getMessage());
        }
    }
}