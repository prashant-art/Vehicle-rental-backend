package com.vehicle_rental_system.rental.exception;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, String requiredRole, String currentRole) {
        super(String.format("%s - Required Role: %s, Your Role: %s", message, requiredRole, currentRole));
    }
}