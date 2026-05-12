package com.vehicle_rental_system.rental.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PaymentRequestDto {

    @NotBlank(message = "Booking ID batao")
    private String bookingId;

    @NotBlank(message = "Payment method select karo")
    private String paymentMethod;  // "CARD", "UPI", "NETBANKING" - dummy ke liye

    private String cardNumber;  // Optional - dummy mein kuch bhi dalo
    private String upiId;  // Optional - dummy
}