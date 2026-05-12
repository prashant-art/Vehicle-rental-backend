package com.vehicle_rental_system.rental.constants;

// Sab common constants ek jagah rakho - badalna easy rahega
public class AppConstants {

    // API Related
    public static final String BASE_API = "/api";
    public static final String AUTH_API = BASE_API + "/auth";
    public static final String VEHICLE_API = BASE_API + "/vehicles";
    public static final String BOOKING_API = BASE_API + "/bookings";
    public static final String PAYMENT_API = BASE_API + "/payments";
    public static final String ADMIN_API = BASE_API + "/admin";
    public static final String OWNER_API = BASE_API + "/owner";

    // Pagination (Future use ke liye)
    public static final Integer DEFAULT_PAGE_SIZE = 10;
    public static final Integer MAX_PAGE_SIZE = 50;

    // JWT
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String AUTHORIZATION_HEADER = "Authorization";

    // Payment - Dummy
    public static final String DUMMY_PAYMENT_PREFIX = "PAY_";
    public static final String DUMMY_TXN_PREFIX = "TXN_";

    // Messages - Hindi + English
    public static final String MSG_EMAIL_EXISTS = "Email already registered hai! Kisi aur email se try karo.";
    public static final String MSG_LOGIN_FAILED = "Login failed! Email ya password galat hai.";
    public static final String MSG_LOGIN_SUCCESS = "Login successful! Welcome back ";
    public static final String MSG_REGISTER_SUCCESS = "Registration successful! Ab login karo.";
    public static final String MSG_VEHICLE_ADDED = "Vehicle add ho gaya! Admin approve karega.";
    public static final String MSG_BOOKING_CREATED = "Booking request send ho gayi! Payment karo and owner approve karega.";
    public static final String MSG_PAYMENT_SUCCESS = "Payment successful! Booking confirmed hai.";
    public static final String MSG_PAYMENT_FAILED = "Payment failed. Dobara try karo.";

    // Vehicle Types
    public static final String VEHICLE_TYPE_2W = "Two Wheeler";
    public static final String VEHICLE_TYPE_4W = "Four Wheeler";

    // Rental Types
    public static final String RENTAL_DAILY = "Daily";
    public static final String RENTAL_WEEKLY = "Weekly";
    public static final String RENTAL_MONTHLY = "Monthly";
}