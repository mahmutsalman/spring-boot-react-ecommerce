package com.ecommerce.app.controller;

import com.ecommerce.app.dto.LoginRequest;
import com.ecommerce.app.dto.LoginResponse;
import com.ecommerce.app.dto.RegisterRequest;
import com.ecommerce.app.dto.RegisterResponse;
import com.ecommerce.app.dto.UnlockRequest;
import com.ecommerce.app.dto.UnlockResponse;
import com.ecommerce.app.dto.UserResponse;
import com.ecommerce.app.entity.User;
import com.ecommerce.app.exception.InvalidInputException;
import com.ecommerce.app.repository.UserRepository;
import com.ecommerce.app.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest request) {
        RegisterResponse response = authService.registerUser(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Register a new admin user
     * Admin-only endpoint (requires ADMIN role)
     * Allows existing admins to create additional admin accounts
     */
    @PostMapping("/register-admin")
    public ResponseEntity<RegisterResponse> registerAdmin(@RequestBody RegisterRequest request) {
        RegisterResponse response = authService.registerAdmin(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.loginUser(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/unlock")
    public ResponseEntity<UnlockResponse> unlockAccount(@RequestBody UnlockRequest request) {
        // Validate email is not empty
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new InvalidInputException("Email is required");
        }

        // Validate email format (basic check)
        if (!request.getEmail().contains("@")) {
            throw new InvalidInputException("Invalid email format");
        }

        UnlockResponse response = authService.unlockAccount(request.getEmail());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole().toString(),
                        user.getActive(),
                        user.getCreatedAt(),
                        user.getUpdatedAt()))
                .collect(Collectors.toList());
    }
}
