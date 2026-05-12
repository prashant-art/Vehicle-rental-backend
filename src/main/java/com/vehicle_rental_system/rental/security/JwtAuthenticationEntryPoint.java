package com.vehicle_rental_system.rental.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vehicle_rental_system.rental.dto.response.ApiResponseDto;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {

        // 🚫 Jab user authenticate nahi hai aur protected endpoint hit karta hai

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");

        // 📦 API response format mein error bhejna
        ApiResponseDto<?> errorResponse = ApiResponseDto.error(
                "Access denied bhai! Please login first or provide valid token.",
                HttpStatus.UNAUTHORIZED.value()
        );

        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(errorResponse));
    }
}