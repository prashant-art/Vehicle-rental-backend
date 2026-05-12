package com.vehicle_rental_system.rental.dto.request;

import com.vehicle_rental_system.rental.model.enums.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class VehicleRequestDto {

    @NotBlank(message = "Vehicle naam batao")
    private String vehicleName;

    @NotBlank(message = "Vehicle number dalna padega")
    @Pattern(regexp = "^[A-Z]{2}[0-9]{2}[A-Z]{2}[0-9]{4}$",
            message = "Number sahi daalo jaise MH12AB1234")
    private String vehicleNumber;

    @NotBlank(message = "Brand batao - Honda, Toyota etc")
    private String brand;

    @NotBlank(message = "Model batao")
    private String model;

    @NotNull(message = "Vehicle type batao - 2W ya 4W")
    private VehicleType vehicleType;

    @Min(value = 1990, message = "1990 se purani gadi mat dalo")
    @Max(value = 2026, message = "Future ki gadi nahi dal sakte")
    private Integer modelYear;

    @NotNull(message = "Fuel type batao - Petrol/Diesel/Electric")
    private FuelType fuelType;

    @NotNull(message = "Transmission type - Manual ya Automatic")
    private TransmissionType transmissionType;

    @Positive(message = "Price positive number hona chahiye")
    private Double pricePerDay;

    @Positive(message = "Weekly price positive hona chahiye")
    private Double pricePerWeek;

    @Positive(message = "Monthly price positive hona chahiye")
    private Double pricePerMonth;

    @Size(max = 1000, message = "Description 1000 characters tak")
    private String description;

    private List<String> imageUrls;  // Photos ke URLs

    @Min(value = 1, message = "Kam se kam 1 banda toh baithega")
    @Max(value = 10, message = "10 se zyada log nahi baithenge")
    private Integer seatingCapacity;

    @NotBlank(message = "Location batao - kaunse city mein available hai")
    private String location;
}