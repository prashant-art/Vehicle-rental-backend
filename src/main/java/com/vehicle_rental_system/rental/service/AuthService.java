package com.vehicle_rental_system.rental.service;

import com.vehicle_rental_system.rental.dto.request.LoginRequestDto;
import com.vehicle_rental_system.rental.dto.request.RegisterRequestDto;
import com.vehicle_rental_system.rental.dto.response.AuthResponseDto;

public interface AuthService {

    // 📝 Register user - naya account banayega
    AuthResponseDto register(RegisterRequestDto request);

    // 🔑 Login user - token dega
    AuthResponseDto login(LoginRequestDto request);

    // ✅ Check karo email already exist karti hai ya nahi
    boolean isEmailExists(String email);
}