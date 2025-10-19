package com.ecommerce.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.app.entity.User;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Hello from E-commerce API!");
        response.put("status", "success");
        response.put("port", "8082");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/test-user")
    public String getTestUser(){
        User testUser = new User();
        testUser.setId((long) 1);

        return "User id : " + testUser.getId();

    }
}
