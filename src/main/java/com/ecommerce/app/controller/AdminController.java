package com.ecommerce.app.controller;

import com.ecommerce.app.dto.DeleteResponse;
import com.ecommerce.app.dto.UserResponse;
import com.ecommerce.app.entity.User;
import com.ecommerce.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    /**
     * Debug endpoint to check current user's authorities
     * Helps troubleshoot authorization issues
     */
    @GetMapping("/debug-auth")
    public ResponseEntity<Map<String, Object>> debugAuth(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.ok(Map.of("message", "No authentication found"));
        }

        List<String> authorities = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
            "username", authentication.getName(),
            "authorities", authorities,
            "authenticated", authentication.isAuthenticated()
        ));
    }

    /**
     * ADMIN-only test endpoint
     * Only accessible by users with ADMIN role
     * USER role will receive 403 Forbidden
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin-only")
    public ResponseEntity<Map<String, String>> adminOnly() {
        return ResponseEntity.ok(Map.of(
            "message", "Welcome Admin! This endpoint is accessible only by ADMIN role",
            "role", "ADMIN"
        ));
    }

    /**
     * Get all users - ADMIN only
     * Returns list of all registered users
     * Only accessible by users with ADMIN role
     * USER role will receive 403 Forbidden
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll()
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

        return ResponseEntity.ok(users);
    }

    /**
     * Delete user by ID - ADMIN only
     * Validates user exists before deletion
     * Only accessible by users with ADMIN role
     * USER role will receive 403 Forbidden
     *
     * @param id the ID of the user to delete
     * @return DeleteResponse with success message
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<DeleteResponse> deleteUser(@PathVariable Long id) {
        // Validate user exists
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        // Delete the user
        userRepository.deleteById(id);

        // Return success response
        DeleteResponse response = new DeleteResponse(
            id,
            "User '" + user.getUsername() + "' deleted successfully",
            true
        );

        return ResponseEntity.ok(response);
    }
}
