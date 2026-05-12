package com.vehicle_rental_system.rental.controller;

import com.vehicle_rental_system.rental.dto.response.ApiResponseDto;
import com.vehicle_rental_system.rental.dto.response.BookingResponseDto;
import com.vehicle_rental_system.rental.dto.response.VehicleResponseDto;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.service.AdminService;
import com.vehicle_rental_system.rental.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")  // Sirf admin access kar sakta hai
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private VehicleService vehicleService;

    // 📊 Dashboard statistics
    @GetMapping("/dashboard/stats")
    public ResponseEntity<ApiResponseDto<Map<String, Object>>> getDashboardStats() {
        Map<String, Object> stats = adminService.getDashboardStats();
        return ResponseEntity.ok(
                ApiResponseDto.success("Dashboard stats", stats)
        );
    }

    // 👥 Get all users
    @GetMapping("/users")
    public ResponseEntity<ApiResponseDto<List<User>>> getAllUsers() {
        List<User> users = adminService.getAllUsers();
        return ResponseEntity.ok(
                ApiResponseDto.success("Total " + users.size() + " users", users)
        );
    }

    // 👤 Get user by ID
    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponseDto<User>> getUserById(@PathVariable String userId) {
        User user = adminService.getUserById(userId);
        return ResponseEntity.ok(
                ApiResponseDto.success("User mil gaya", user)
        );
    }

    // 🔄 Update user status (Active/Inactive)
    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<ApiResponseDto<User>> updateUserStatus(
            @PathVariable String userId,
            @RequestParam boolean isActive) {

        User user = adminService.updateUserStatus(userId, isActive);
        String message = isActive ? "User active kar diya" : "User deactivate kar diya";
        return ResponseEntity.ok(
                ApiResponseDto.success(message, user)
        );
    }

    // ❌ Delete user
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponseDto<String>> deleteUser(@PathVariable String userId) {
        adminService.deleteUser(userId);
        return ResponseEntity.ok(
                ApiResponseDto.success("User delete ho gaya", "User ID: " + userId)
        );
    }

    // 🚗 Get all vehicles (including unapproved)
    @GetMapping("/vehicles/all")
    public ResponseEntity<ApiResponseDto<List<VehicleResponseDto>>> getAllVehicles() {
        List<VehicleResponseDto> vehicles = adminService.getAllVehiclesAdmin();
        return ResponseEntity.ok(
                ApiResponseDto.success("Total " + vehicles.size() + " vehicles", vehicles)
        );
    }

    // ✅ Approve or reject vehicle
    @PatchMapping("/vehicles/{vehicleId}/approve")
    public ResponseEntity<ApiResponseDto<VehicleResponseDto>> approveVehicle(
            @PathVariable String vehicleId,
            @RequestParam boolean approve,
            @RequestParam(required = false) String rejectionReason) {

        VehicleResponseDto vehicle = vehicleService.approveVehicle(vehicleId, approve, rejectionReason);
        String message = approve ? "Vehicle approved!" : "Vehicle rejected!";
        return ResponseEntity.ok(
                ApiResponseDto.success(message, vehicle)
        );
    }

    // 📝 Get pending approval vehicles
    @GetMapping("/vehicles/pending")
    public ResponseEntity<ApiResponseDto<List<VehicleResponseDto>>> getPendingVehicles() {
        List<VehicleResponseDto> vehicles = vehicleService.getPendingApprovalVehicles();
        return ResponseEntity.ok(
                ApiResponseDto.success(vehicles.size() + " vehicles pending approval", vehicles)
        );
    }

    // 📋 Get all bookings
    @GetMapping("/bookings/all")
    public ResponseEntity<ApiResponseDto<List<BookingResponseDto>>> getAllBookings() {
        List<BookingResponseDto> bookings = adminService.getAllBookings();
        return ResponseEntity.ok(
                ApiResponseDto.success("Total " + bookings.size() + " bookings", bookings)
        );
    }

    // 📈 Revenue analytics
    @GetMapping("/analytics/revenue")
    public ResponseEntity<ApiResponseDto<Map<String, Object>>> getRevenueAnalytics() {
        Map<String, Object> analytics = adminService.getRevenueAnalytics();
        return ResponseEntity.ok(
                ApiResponseDto.success("Revenue analytics", analytics)
        );
    }
}