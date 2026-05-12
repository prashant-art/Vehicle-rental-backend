package com.vehicle_rental_system.rental.model;

import com.vehicle_rental_system.rental.model.enums.*;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    private String id;  // Booking ID - unique

    // Kon aur kya book kar raha hai
    private String userId;  // Customer ka ID jo book kar raha hai
    private String vehicleId;  // Kaunsi vehicle book ho rahi hai

    // Rental Details
    private RentalType rentalType;  // DAILY, WEEKLY, MONTHLY
    private Integer rentalDuration;  // Kitne units - e.g., 2 days ya 3 weeks
    private LocalDateTime startDate;  // Kab se leni hai
    private LocalDateTime endDate;  // Kab tak leni hai (calculated)

    // Price Calculation
    private Double pricePerUnit;  // Per day/week/month ka price
    private Double totalAmount;  // Total price = pricePerUnit * rentalDuration

    // Status Tracking
    private BookingStatus bookingStatus;  // PENDING, CONFIRMED, ACTIVE, COMPLETED, CANCELLED
    private PaymentStatus paymentStatus;  // PENDING, PAID, FAILED, REFUNDED

    // Payment Details (dummy ke liye)
    private String paymentId;  // Dummy payment ID - "PAY_" + random
    private LocalDateTime paymentDate;  // Kab payment hui

    // Booking Timeline
    private LocalDateTime bookingDate;  // Kab booking ki request aayi
    private LocalDateTime approvedDate;  // Kab admin/owner ne approve kiya
    private LocalDateTime cancelledDate;  // Kab cancel hui

    // Additional Info
    private String customerNote;  // Customer kuch kehna chahta hai like "I need delivery"
    private String ownerNote;  // Owner ka note - "Vehicle available hai"

    // Ye check karne ke liye ki booking cancel ho sakti hai ya nahi
    public boolean isCancellable() {
        return bookingStatus != null && bookingStatus.canCancel();
    }

    // Ye check karne ke liye ki booking active hai
    public boolean isActiveBooking() {
        return bookingStatus != null && bookingStatus.isActive();
    }
}