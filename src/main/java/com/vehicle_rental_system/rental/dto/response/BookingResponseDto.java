package com.vehicle_rental_system.rental.dto.response;

import com.vehicle_rental_system.rental.model.enums.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class BookingResponseDto {

    private String id;
    private String vehicleId;
    private String vehicleName;  // Frontend dikhane ke liye
    private String vehicleImageUrl;  // Thumbnail ke liye

    private RentalType rentalType;
    private Integer rentalDuration;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private Double pricePerUnit;
    private Double totalAmount;

    private BookingStatus bookingStatus;
    private PaymentStatus paymentStatus;

    private LocalDateTime bookingDate;
    private String customerName;
    private String customerPhone;

    // Helper method - human readable status ke liye
    public String getStatusMessage() {
        switch (bookingStatus) {
            case PENDING:
                return "Pending hai - Approval ka wait karo";
            case CONFIRMED:
                return "Confirm ho gaya - Gaadi ready hai";
            case ACTIVE:
                return "Active hai - Enjoy your ride!";
            case COMPLETED:
                return "Complete ho gaya - Thank you!";
            case CANCELLED:
                return "Cancel ho gaya - Next time";
            default:
                return "Status unknown";
        }
    }
}