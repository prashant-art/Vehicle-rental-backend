package com.vehicle_rental_system.rental.dto.response;

import com.vehicle_rental_system.rental.model.enums.UserRole;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponseDto {

    private String message;  // "Login successful" ya "Registration successful"
    private boolean success;  // True/false
    private String token;  // JWT token - frontend isko store karega
    private String userId;
    private String name;
    private String email;
    private String phoneNumber;
    private UserRole role;
    private String profileImageUrl;
}