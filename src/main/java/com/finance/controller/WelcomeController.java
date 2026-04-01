package com.finance.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*", maxAge = 3600)
public class WelcomeController {

    @GetMapping("/")
    public ResponseEntity<Map<String, String>> welcome() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Welcome to Finance Backend API");
        response.put("version", "1.0.0");
        response.put("status", "Online");
        response.put("documentation", "http://localhost:8080/api/auth/health");
        response.put("loginEndpoint", "POST /api/auth/login");
        response.put("note", "Use /api/auth/login to authenticate. Default credentials: admin/admin123");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
