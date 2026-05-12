package com.vehicle_rental_system.rental.service.impl;

import com.vehicle_rental_system.rental.config.JwtUtil;
import com.vehicle_rental_system.rental.dto.request.LoginRequestDto;
import com.vehicle_rental_system.rental.dto.request.RegisterRequestDto;
import com.vehicle_rental_system.rental.dto.response.AuthResponseDto;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.repository.UserRepository;
import com.vehicle_rental_system.rental.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public AuthResponseDto register(RegisterRequestDto request) {

        // ✅ Pehle check karo email already exist to nahi karti
        if (userRepository.existsByEmail(request.getEmail())) {
            return AuthResponseDto.builder()
                    .success(false)
                    .message("Email already registered hai! Kisi aur email se try karo.")
                    .build();
        }

        // 🆕 Naya user create karna
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))  // Password encrypt karke store
                .phoneNumber(request.getPhoneNumber())
                .role(request.getRole())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .profileImageUrl(request.getProfileImageUrl())
                .build();

        // 💾 Database mein save karna
        User savedUser = userRepository.save(user);

        // 🎫 Token generate karna
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(savedUser.getEmail())
                .password(savedUser.getPassword())
                .authorities(savedUser.getRole().getRoleCode())
                .build();

        String token = jwtUtil.generateToken(userDetails);

        // 📦 Response bhejna
        return AuthResponseDto.builder()
                .success(true)
                .message("🎉 Registration successful! Ab login karo.")
                .token(token)
                .userId(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .profileImageUrl(savedUser.getProfileImageUrl())
                .build();
    }

    @Override
    public AuthResponseDto login(LoginRequestDto request) {

        try {
            // 🔐 Authentication attempt
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // ✅ Authentication successful
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 📧 User details fetch karna
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User nahi mila"));

            // 🎫 Token generate karna
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);

            // 📦 Response bhejna
            return AuthResponseDto.builder()
                    .success(true)
                    .message("✅ Login successful! Welcome back " + user.getName())
                    .token(token)
                    .userId(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .phoneNumber(user.getPhoneNumber())
                    .role(user.getRole())
                    .profileImageUrl(user.getProfileImageUrl())
                    .build();

        } catch (Exception e) {
            // ❌ Login failed
            return AuthResponseDto.builder()
                    .success(false)
                    .message("❌ Login failed! Email ya password galat hai.")
                    .build();
        }
    }

    @Override
    public boolean isEmailExists(String email) {
        return userRepository.existsByEmail(email);
    }
}