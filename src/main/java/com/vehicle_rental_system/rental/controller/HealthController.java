package com.vehicle_rental_system.rental.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {
    @GetMapping("/health")
    public Map<String, String> checkHealth() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("message", "Vehicle Rental System is running smoothly");
        return status;
    }
    // Naya endpoint for browser view
    @GetMapping("/status")
    public String getStatusPage() {
        return "<html>" +
                "<body style='font-family: Arial, sans-serif; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; background-color: #f4f4f9;'>" +
                "  <div style='text-align: center; padding: 50px; background: white; border-radius: 10px; box-shadow: 0 4px 8px rgba(0,0,0,0.1);'>" +
                "    <h1 style='color: #2ecc71;'>Success!</h1>" +
                "    <p style='font-size: 20px; color: #34495e;'>Your backend is <b>Running Successfully</b>.</p>" +
                "    <hr style='border: 0; height: 1px; background: #eee;'>" +
                "    <p style='color: #7f8c8d;'>Spring Boot Version: 3.5.14</p>" +
                "  </div>" +
                "</body>" +
                "</html>";
    }
    @GetMapping("/api/health")
    public String healthCheck() {
        return "Backend is running 🚀";
    }
}
