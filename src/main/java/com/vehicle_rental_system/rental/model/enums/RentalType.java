package com.vehicle_rental_system.rental.model.enums;


import lombok.Getter;

@Getter
public enum RentalType {

    DAILY("DAILY", "Daily rent", 1),
    WEEKLY("WEEKLY", "Weekly rent - Saste mein", 7),
    MONTHLY("MONTHLY", "Monthly rent - Sabse sasta", 30);

    private final String type;
    private final String description;
    private final int daysMultiplier;  // Kitne din ka rent hai

    RentalType(String type, String description, int daysMultiplier) {
        this.type = type;
        this.description = description;
        this.daysMultiplier = daysMultiplier;
    }

    // Duration ke hisaab se days calculate karna
    public int calculateDays(int duration) {
        return duration * this.daysMultiplier;
    }
}