package com.vehicle_rental_system.rental.model.enums;


import lombok.Getter;

@Getter
public enum FuelType {

    PETROL("Petrol", "Petrol engine - Common hai"),
    DIESEL("Diesel", "Diesel engine - Powerful but thoda mehnga"),
    ELECTRIC("Electric", "Electric vehicle - Eco-friendly, charging chahiye"),
    HYBRID("Hybrid", "Hybrid - Dono mein best");

    private final String displayName;
    private final String description;

    FuelType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
}