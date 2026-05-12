package com.vehicle_rental_system.rental.service;

import com.vehicle_rental_system.rental.dto.request.PaymentRequestDto;
import com.vehicle_rental_system.rental.dto.response.PaymentResponseDto;

public interface PaymentService {

    // 💳 Dummy payment process - Always success
    PaymentResponseDto processPayment(PaymentRequestDto request, String userId);

    // 🔍 Payment status check karna
    PaymentResponseDto getPaymentStatus(String bookingId);
}