package com.ecommerce.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
public class UserController {

    /**
     * USER-only endpoint
     * Only accessible by users with USER role
     * ADMIN role will receive 403 Forbidden
     */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user-only")
    public ResponseEntity<Map<String, String>> userOnly() {
        return ResponseEntity.ok(Map.of(
            "message", "Welcome! This endpoint is accessible only by USER role",
            "role", "USER"
        ));
    }

    /**
     * Dashboard endpoint for both USER and ADMIN roles
     * Accessible by both USER and ADMIN roles
     * Returns email and role information
     */
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard(Authentication authentication) {
        // Extract email (username in our case)
        String email = authentication.getName();

        // Extract roles from authorities
        String roles = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .map(auth -> auth.replace("ROLE_", "")) // Remove "ROLE_" prefix for cleaner display
            .collect(Collectors.joining(", "));

        return ResponseEntity.ok(Map.of(
            "message", "Welcome to your dashboard!",
            "email", email,
            "role", roles,
            "authenticated", true
        ));
    }
}
