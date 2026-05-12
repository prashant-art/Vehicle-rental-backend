package com.vehicle_rental_system.rental.service;

import com.vehicle_rental_system.rental.dto.request.VehicleRequestDto;
import com.vehicle_rental_system.rental.dto.response.VehicleResponseDto;
import com.vehicle_rental_system.rental.model.enums.FuelType;
import com.vehicle_rental_system.rental.model.enums.VehicleStatus;
import com.vehicle_rental_system.rental.model.enums.VehicleType;

import java.util.List;

public interface VehicleService {

    // 🚗 Add new vehicle (Owner/Admin)
    VehicleResponseDto addVehicle(VehicleRequestDto request, String ownerId);

    // ✏️ Update vehicle details
    VehicleResponseDto updateVehicle(String vehicleId, VehicleRequestDto request, String userId);

    // ❌ Delete vehicle
    boolean deleteVehicle(String vehicleId, String userId);

    // 📋 Get all vehicles (with filters)
    List<VehicleResponseDto> getAllVehicles(
            VehicleType vehicleType,
            FuelType fuelType,
            Double minPrice,
            Double maxPrice,
            String location
    );

    // 🔍 Get single vehicle by ID
    VehicleResponseDto getVehicleById(String vehicleId);

    // 👤 Get owner ke saare vehicles
    List<VehicleResponseDto> getVehiclesByOwner(String ownerId);

    // ✅ Update vehicle status (Available, Maintenance etc)
    VehicleResponseDto updateVehicleStatus(String vehicleId, VehicleStatus status, String userId);

    // 👍 Admin approve vehicle
    VehicleResponseDto approveVehicle(String vehicleId, boolean approve, String rejectionReason);

    // 📊 Get pending approval vehicles (Admin)
    List<VehicleResponseDto> getPendingApprovalVehicles();
}