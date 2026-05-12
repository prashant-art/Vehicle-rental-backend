package com.vehicle_rental_system.rental.model.enums;


import lombok.Getter;

@Getter
public enum PaymentStatus {

    PENDING("PENDING", "Payment pending hai - Abhi payment nahi hui"),
    PAID("PAID", "✅ Payment successful - Payment ho gayi (dummy mode)"),
    FAILED("FAILED", "Payment failed - Dobara try karo"),
    REFUNDED("REFUNDED", "Refund ho gaya - Paise wapas aa gaye");

    private final String status;
    private final String message;

    PaymentStatus(String status, String message) {
        this.status = status;
        this.message = message;
    }

    // Kya payment successful hai?
    public boolean isSuccess() {
        return this == PAID;
    }
}