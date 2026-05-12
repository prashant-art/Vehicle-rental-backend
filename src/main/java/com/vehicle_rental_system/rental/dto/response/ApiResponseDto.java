package com.vehicle_rental_system.rental.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponseDto<T> {  // Generic - kisi bhi type ka data le sakta hai

    private boolean success;
    private String message;
    private T data;  // Actual data - VehicleResponseDto, BookingResponseDto etc
    private String timestamp;
    private Integer statusCode;

    // Success response ke liye helper method
    public static <T> ApiResponseDto<T> success(String message, T data) {
        return ApiResponseDto.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(java.time.LocalDateTime.now().toString())
                .statusCode(200)
                .build();
    }

    // Failure/Error response ke liye helper method
    public static <T> ApiResponseDto<T> error(String message, Integer statusCode) {
        return ApiResponseDto.<T>builder()
                .success(false)
                .message(message)
                .data(null)
                .timestamp(java.time.LocalDateTime.now().toString())
                .statusCode(statusCode)
                .build();
    }
}