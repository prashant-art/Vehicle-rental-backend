package com.vehicle_rental_system.rental.exception;

public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exist karta hai with %s: '%s' - Koi aur use karo",
                resourceName, fieldName, fieldValue));
    }
}