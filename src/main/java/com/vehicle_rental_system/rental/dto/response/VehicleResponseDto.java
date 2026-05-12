package com.vehicle_rental_system.rental.dto.response;

import com.vehicle_rental_system.rental.model.enums.*;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class VehicleResponseDto {

    private String id;
    private String vehicleName;
    private String vehicleNumber;
    private String brand;
    private String model;
    private VehicleType vehicleType;
    private Integer modelYear;
    private FuelType fuelType;
    private TransmissionType transmissionType;
    private Double pricePerDay;
    private Double pricePerWeek;
    private Double pricePerMonth;
    private VehicleStatus status;
    private String description;
    private List<String> imageUrls;
    private Integer seatingCapacity;
    private String location;
    private String ownerName;  // Owner ka naam - frontend dikhane ke liye
    private boolean isApprovedByAdmin;

    // Helper method - frontend ke liye formatted price
    public String getFormattedDailyPrice() {
        return "₹" + pricePerDay + "/day";
    }
}