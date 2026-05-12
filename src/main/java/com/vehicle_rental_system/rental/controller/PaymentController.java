package com.vehicle_rental_system.rental.controller;

import com.vehicle_rental_system.rental.dto.request.PaymentRequestDto;
import com.vehicle_rental_system.rental.dto.response.ApiResponseDto;
import com.vehicle_rental_system.rental.dto.response.PaymentResponseDto;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.repository.UserRepository;
import com.vehicle_rental_system.rental.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private UserRepository userRepository;  // ✅ ADD THIS

    // ✅ FIXED - Returns actual MongoDB ID
    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User nahi mila with email: " + email));

        System.out.println("PaymentController - User ID: " + user.getId());  // Debug
        return user.getId();
    }

    @PostMapping("/process")
    public ResponseEntity<ApiResponseDto<PaymentResponseDto>> processPayment(
            @Valid @RequestBody PaymentRequestDto request) {

        try {
            String userId = getCurrentUserId();
            System.out.println("Processing payment for userId: " + userId);
            System.out.println("For bookingId: " + request.getBookingId());

            PaymentResponseDto response = paymentService.processPayment(request, userId);

            String message = response.isSuccess()
                    ? "✅ Payment successful! Booking confirmed hai."
                    : "❌ Payment failed. Dobara try karo.";

            return ResponseEntity.ok(
                    ApiResponseDto.success(message, response)
            );
        } catch (Exception e) {
            System.out.println("Payment error: " + e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), 400));
        }
    }

    @GetMapping("/status/{bookingId}")
    public ResponseEntity<ApiResponseDto<PaymentResponseDto>> getPaymentStatus(
            @PathVariable String bookingId) {

        try {
            PaymentResponseDto response = paymentService.getPaymentStatus(bookingId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Payment status", response)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), 400));
        }
    }
}