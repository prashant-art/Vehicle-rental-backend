package com.vehicle_rental_system.rental.model.enums;


import lombok.Getter;

@Getter
public enum TransmissionType {

    MANUAL("Manual", "Manual gear - Purane professionals ke liye"),
    AUTOMATIC("Automatic", "Automatic gear - Aaram se chalao");

    private final String displayName;
    private final String description;

    TransmissionType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
}