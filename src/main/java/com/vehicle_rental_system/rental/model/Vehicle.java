package com.vehicle_rental_system.rental.model;

import com.vehicle_rental_system.rental.model.enums.*;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    private String id;  // Vehicle ki unique ID

    // Basic Info
    private String vehicleName;  // Jaise "Honda Activa" ya "Maruti Suzuki Swift"
    private String vehicleNumber;  // Registration number - unique per vehicle
    private String brand;  // Company - Honda, Toyota, etc.
    private String model;  // Model name

    // Vehicle Specifications (documentation mein diye gaye fields)
    private VehicleType vehicleType;  // TWO_WHEELER ya FOUR_WHEELER
    private Integer modelYear;  // Model ka saal - 2020, 2021, etc.
    private FuelType fuelType;  // PETROL, DIESEL, ELECTRIC, HYBRID
    private TransmissionType transmissionType;  // MANUAL ya AUTOMATIC

    // Rental Pricing - 3 types ke rent
    private Double pricePerDay;  // Ek din ka rent
    private Double pricePerWeek;  // Ek week ka rent (thoda discount)
    private Double pricePerMonth;  // Ek month ka rent (sabse zyada discount)

    // Status and Availability
    private VehicleStatus status;  // AVAILABLE, BOOKED, UNDER_MAINTENANCE, NOT_AVAILABLE
    private boolean isAvailableForBooking;  // True/false - booking ke time check karna

    // Owner Info - kaunsi agency ka vehicle hai
    private String ownerId;  // AGENCY_OWNER ka user id

    // Additional Details
    private String description;  // Vehicle ke baare mein extra info
    private List<String> imageUrls;  // Photos ke URLs
    private Integer seatingCapacity;  // Kitne log baithenge - 2,4,5,7 etc.
    private String location;  // Vehicle kaha available hai (city/area)

    // Admin Approval
    private boolean isApprovedByAdmin;  // Admin ne approve kiya ya nahi
    private String rejectionReason;  // Agar reject kiya to reason

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Ye method booking ke time price calculate karne mein help karega
    // RentalType ke hisaab se price return karega
    public Double getPriceByRentalType(RentalType rentalType) {
        switch (rentalType) {
            case WEEKLY:
                return pricePerWeek;
            case MONTHLY:
                return pricePerMonth;
            default:
                return pricePerDay;
        }
    }
}