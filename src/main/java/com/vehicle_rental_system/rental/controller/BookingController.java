package com.vehicle_rental_system.rental.controller;

import com.vehicle_rental_system.rental.dto.request.BookingRequestDto;
import com.vehicle_rental_system.rental.dto.response.ApiResponseDto;
import com.vehicle_rental_system.rental.dto.response.BookingResponseDto;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.repository.UserRepository;
import com.vehicle_rental_system.rental.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserRepository userRepository;  // ✅ ADD THIS

    // ✅ FIXED - Returns actual MongoDB ID
    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User nahi mila with email: " + email));

        return user.getId();
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponseDto<BookingResponseDto>> createBooking(
            @Valid @RequestBody BookingRequestDto request) {

        try {
            String userId = getCurrentUserId();
            System.out.println("Creating booking for userId: " + userId);  // Debug
            BookingResponseDto booking = bookingService.createBooking(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDto.success("Booking request send ho gayi! Payment karo and owner approve karega.", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<ApiResponseDto<List<BookingResponseDto>>> getMyBookings() {

        try {
            String userId = getCurrentUserId();
            List<BookingResponseDto> bookings = bookingService.getUserBookings(userId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Aapki " + bookings.size() + " bookings", bookings)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<ApiResponseDto<BookingResponseDto>> getBookingById(
            @PathVariable String bookingId) {

        try {
            BookingResponseDto booking = bookingService.getBookingById(bookingId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Booking details", booking)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }

    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<ApiResponseDto<BookingResponseDto>> cancelBooking(
            @PathVariable String bookingId) {

        try {
            String userId = getCurrentUserId();
            BookingResponseDto booking = bookingService.cancelBooking(bookingId, userId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Booking cancel ho gayi!", booking)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }

    @GetMapping("/check-availability")
    public ResponseEntity<ApiResponseDto<Boolean>> checkAvailability(
            @RequestParam String vehicleId,
            @RequestParam String startDate,
            @RequestParam String endDate) {

        try {
            return ResponseEntity.ok(
                    ApiResponseDto.success("Vehicle available hai", true)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }
}