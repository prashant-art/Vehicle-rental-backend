package com.vehicle_rental_system.rental.controller;

import com.vehicle_rental_system.rental.dto.response.ApiResponseDto;
import com.vehicle_rental_system.rental.dto.response.BookingResponseDto;
import com.vehicle_rental_system.rental.dto.response.VehicleResponseDto;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.repository.UserRepository;
import com.vehicle_rental_system.rental.service.BookingService;
import com.vehicle_rental_system.rental.service.OwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/owner")
@PreAuthorize("hasRole('OWNER')")
public class OwnerController {

    @Autowired
    private OwnerService ownerService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserRepository userRepository;  // ✅ ADD THIS

    // ✅ FIXED - Returns actual MongoDB ID, not email
    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();  // Email from JWT

        System.out.println("Current user email: " + email);  // Debug ke liye

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User nahi mila with email: " + email));

        System.out.println("Found user ID: " + user.getId());  // Debug ke liye

        return user.getId();
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<ApiResponseDto<Map<String, Object>>> getOwnerStats() {
        String ownerId = getCurrentUserId();
        System.out.println("Owner ID for stats: " + ownerId);  // Debug
        Map<String, Object> stats = ownerService.getOwnerStats(ownerId);
        return ResponseEntity.ok(
                ApiResponseDto.success("Aapke business stats", stats)
        );
    }

    @GetMapping("/my-vehicles")
    public ResponseEntity<ApiResponseDto<List<VehicleResponseDto>>> getMyVehicles() {
        String ownerId = getCurrentUserId();
        List<VehicleResponseDto> vehicles = ownerService.getMyVehicles(ownerId);
        return ResponseEntity.ok(
                ApiResponseDto.success("Aapki " + vehicles.size() + " vehicles", vehicles)
        );
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<ApiResponseDto<List<BookingResponseDto>>> getMyVehicleBookings() {
        String ownerId = getCurrentUserId();
        List<BookingResponseDto> bookings = ownerService.getMyVehicleBookings(ownerId);
        return ResponseEntity.ok(
                ApiResponseDto.success("Total " + bookings.size() + " bookings aapki vehicles pe", bookings)
        );
    }

    @PatchMapping("/bookings/{bookingId}/approve")
    public ResponseEntity<ApiResponseDto<BookingResponseDto>> approveBooking(
            @PathVariable String bookingId) {

        try {
            String ownerId = getCurrentUserId();
            BookingResponseDto booking = bookingService.approveBooking(bookingId, ownerId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Booking approved! Customer ko confirm kar do.", booking)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), 400));
        }
    }

    @PatchMapping("/bookings/{bookingId}/complete")
    public ResponseEntity<ApiResponseDto<BookingResponseDto>> completeBooking(
            @PathVariable String bookingId) {

        try {
            String ownerId = getCurrentUserId();
            BookingResponseDto booking = bookingService.completeBooking(bookingId, ownerId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Booking completed! Vehicle wapas aa gaya.", booking)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), 400));
        }
    }

    @GetMapping("/vehicles/{vehicleId}/bookings")
    public ResponseEntity<ApiResponseDto<List<BookingResponseDto>>> getVehicleBookings(
            @PathVariable String vehicleId) {

        try {
            String ownerId = getCurrentUserId();
            List<BookingResponseDto> bookings = ownerService.getVehicleBookingHistory(vehicleId, ownerId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Is vehicle ki " + bookings.size() + " bookings", bookings)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), 400));
        }
    }
}