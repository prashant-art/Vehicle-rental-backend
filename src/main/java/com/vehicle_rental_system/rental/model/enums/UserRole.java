package com.vehicle_rental_system.rental.model.enums;

// Lombok se getters automatically aa jayenge
import lombok.Getter;

@Getter
public enum UserRole {

    CUSTOMER("ROLE_CUSTOMER", "Grahak - Vehicle book kar sakta hai"),
    AGENCY_OWNER("ROLE_OWNER", "Agency Malik - Vehicle manage kar sakta hai"),
    ADMIN("ROLE_ADMIN", "Admin - Poora system control");

    private final String roleCode;
    private final String description;  // Hindi+English description

    // Constructor - private hota hai enum ka
    UserRole(String roleCode, String description) {
        this.roleCode = roleCode;
        this.description = description;
    }

    // Ye helper method check karne ke liye ki kya role customer hai
    public boolean isCustomer() {
        return this == CUSTOMER;
    }

    // Ye check karne ke liye ki kya role owner hai
    public boolean isOwner() {
        return this == AGENCY_OWNER;
    }

    // Ye check karne ke liye ki kya role admin hai
    public boolean isAdmin() {
        return this == ADMIN;
    }
}