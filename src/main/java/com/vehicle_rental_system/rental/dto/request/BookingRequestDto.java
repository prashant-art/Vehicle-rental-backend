package com.vehicle_rental_system.rental.dto.request;

import com.vehicle_rental_system.rental.model.enums.RentalType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingRequestDto {

    @NotBlank(message = "Vehicle ID toh batao kaunsi book karni hai")
    private String vehicleId;

    @NotNull(message = "Rental type batao - Daily/Weekly/Monthly")
    private RentalType rentalType;

    @Min(value = 1, message = "Kam se kam 1 din/week/month toh book karo")
    @Max(value = 30, message = "Zyada se zyada 30 units book kar sakte ho")
    private Integer rentalDuration;  // Kitne days/weeks/months

    @NotNull(message = "Start date batao kab se leni hai")
    @FutureOrPresent(message = "Start date aaj ki ya future ki honi chahiye")
    private LocalDateTime startDate;

    @Size(max = 500, message = "500 characters se zyada mat likho")
    private String customerNote;  // Optional - jaise "Delivery chahiye"
}