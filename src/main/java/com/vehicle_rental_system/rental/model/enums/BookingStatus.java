package com.vehicle_rental_system.rental.model.enums;



import lombok.Getter;

@Getter
public enum BookingStatus {

    PENDING("PENDING", "Pending hai - Approval ka wait kar raha hai"),
    CONFIRMED("CONFIRMED", "Confirm ho gaya - Booking pakki hai"),
    ACTIVE("ACTIVE", "Active hai - Abhi vehicle use ho raha hai"),
    COMPLETED("COMPLETED", "Complete ho gaya - Vehicle return ho chuka"),
    CANCELLED("CANCELLED", "Cancel ho gaya - Booking cancel kar di gayi");

    private final String status;
    private final String description;

    BookingStatus(String status, String description) {
        this.status = status;
        this.description = description;
    }

    // Kya is status mein cancel kar sakte hain?
    public boolean canCancel() {
        return this == PENDING || this == CONFIRMED;
    }

    // Kya booking active hai?
    public boolean isActive() {
        return this == CONFIRMED || this == ACTIVE;
    }
}