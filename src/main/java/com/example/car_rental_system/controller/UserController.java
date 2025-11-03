/* FILE: src/main/java/com/example/car_rental_system/controller/UserController.java */

package com.example.car_rental_system.controller;

import com.example.car_rental_system.dto.LoginDTO;
import com.example.car_rental_system.dto.RegisterDTO;
import com.example.car_rental_system.dto.ResetPasswordDTO;
import com.example.car_rental_system.model.User;
import com.example.car_rental_system.service.AuthService;
import com.example.car_rental_system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity; // Import this
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map; // Import this

@RestController
@RequestMapping("/api/users") // <-- CHANGED TO A STANDARD API PATH
@CrossOrigin(origins = "http://localhost:3000") // <-- CHANGED TO SPECIFIC ORIGIN
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    // --- Note: I am moving your Auth endpoints to a separate Auth controller ---
    // --- This controller should only be for managing User data ---

    // ✅ Get all users (Admin)
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // ✅ Get one user by ID
    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    // --- THIS IS THE NEW ENDPOINT FOR PROFILE EDITS ---
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, String> updates) {
        try {
            User updatedUser = userService.updateUserProfile(id, updates);
            // Return the complete, updated user object
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    // --------------------------------------------------

    // ✅ Delete a user (Admin)
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    // --- Your Auth endpoints should be in AuthController ---
    // But for now, I will leave them here.
    // Make sure your frontend API calls match /api/users/register

    @PostMapping("/register")
    public User registerUser(@RequestBody RegisterDTO dto) {
        return authService.register(dto);
    }

    @PostMapping("/login")
    public User loginUser(@RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }

    @PostMapping("/reset-password")
    public boolean resetPassword(@RequestBody ResetPasswordDTO resetPasswordDTO) {
        return authService.resetPassword(resetPasswordDTO);
    }
}