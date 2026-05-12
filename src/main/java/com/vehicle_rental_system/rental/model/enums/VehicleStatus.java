package com.vehicle_rental_system.rental.model.enums;



import lombok.Getter;

@Getter
public enum VehicleStatus {

    AVAILABLE("AVAILABLE", "Available hai - Book kar sakte ho"),
    BOOKED("BOOKED", "Already booked - Kisi aur ne le liya"),
    UNDER_MAINTENANCE("MAINTENANCE", "Service mein hai - Thodi der baad aao"),
    NOT_AVAILABLE("NOT_AVAILABLE", "Filhaal nahi milega");

    private final String status;
    private final String message;  // User-friendly message in Hindi+English

    VehicleStatus(String status, String message) {
        this.status = status;
        this.message = message;
    }

    // Check karo ki vehicle book karne layak hai ya nahi
    public boolean isAvailableForBooking() {
        return this == AVAILABLE;
    }
}