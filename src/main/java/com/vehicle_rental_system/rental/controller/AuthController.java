package com.vehicle_rental_system.rental.controller;

import com.vehicle_rental_system.rental.dto.request.LoginRequestDto;
import com.vehicle_rental_system.rental.dto.request.RegisterRequestDto;
import com.vehicle_rental_system.rental.dto.response.ApiResponseDto;
import com.vehicle_rental_system.rental.dto.response.AuthResponseDto;
import com.vehicle_rental_system.rental.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // 📝 Register new user - Account banane ka endpoint
    @PostMapping("/register")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>> register(
            @Valid @RequestBody RegisterRequestDto request) {

        try {
            AuthResponseDto response = authService.register(request);

            if (response.isSuccess()) {
                return ResponseEntity.ok(
                        ApiResponseDto.success(response.getMessage(), response)
                );
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponseDto.error(response.getMessage(), HttpStatus.BAD_REQUEST.value()));
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponseDto.error("Kuch gadbad ho gayi: " + e.getMessage(),
                            HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }

    // 🔑 Login user - Token lene ka endpoint
    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>> login(
            @Valid @RequestBody LoginRequestDto request) {

        try {
            AuthResponseDto response = authService.login(request);

            if (response.isSuccess()) {
                return ResponseEntity.ok(
                        ApiResponseDto.success(response.getMessage(), response)
                );
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponseDto.error(response.getMessage(), HttpStatus.UNAUTHORIZED.value()));
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponseDto.error("Login failed: " + e.getMessage(),
                            HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }

    // ✅ Check email exists ya nahi - Registration se pehle use karna
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponseDto<Boolean>> checkEmailExists(
            @RequestParam String email) {

        boolean exists = authService.isEmailExists(email);
        String message = exists ? "Email already registered hai" : "Email use kar sakte ho";

        return ResponseEntity.ok(
                ApiResponseDto.success(message, exists)
        );
    }
}