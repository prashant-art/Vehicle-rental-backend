package com.vehicle_rental_system.rental.model.enums;

import lombok.Getter;

@Getter
public enum VehicleType {

    TWO_WHEELER("2W", "Do pahiye - Scooter, Motorcycle"),
    FOUR_WHEELER("4W", "Char pahiye - Car, SUV, Sedan");

    private final String code;
    private final String description;

    VehicleType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    // Code ke basis pe enum find karne ke liye
    public static VehicleType fromCode(String code) {
        for (VehicleType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return TWO_WHEELER; // default
    }
}