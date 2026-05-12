package com.vehicle_rental_system.rental.service.impl;

import com.vehicle_rental_system.rental.dto.request.VehicleRequestDto;
import com.vehicle_rental_system.rental.dto.response.VehicleResponseDto;
import com.vehicle_rental_system.rental.model.enums.FuelType;
import com.vehicle_rental_system.rental.model.enums.VehicleStatus;
import com.vehicle_rental_system.rental.model.enums.VehicleType;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.model.Vehicle;
import com.vehicle_rental_system.rental.repository.UserRepository;
import com.vehicle_rental_system.rental.repository.VehicleRepository;
import com.vehicle_rental_system.rental.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public VehicleResponseDto addVehicle(VehicleRequestDto request, String ownerId) {

        // 👤 Owner exist karta hai ya nahi check karo
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner nahi mila"));

        // 🚗 Naya vehicle create karo
        Vehicle vehicle = Vehicle.builder()
                .vehicleName(request.getVehicleName())
                .vehicleNumber(request.getVehicleNumber())
                .brand(request.getBrand())
                .model(request.getModel())
                .vehicleType(request.getVehicleType())
                .modelYear(request.getModelYear())
                .fuelType(request.getFuelType())
                .transmissionType(request.getTransmissionType())
                .pricePerDay(request.getPricePerDay())
                .pricePerWeek(request.getPricePerWeek())
                .pricePerMonth(request.getPricePerMonth())
                .status(VehicleStatus.AVAILABLE)
                .isAvailableForBooking(true)
                .ownerId(ownerId)
                .description(request.getDescription())
                .imageUrls(request.getImageUrls())
                .seatingCapacity(request.getSeatingCapacity())
                .location(request.getLocation())
                .isApprovedByAdmin(false)  // Initially admin approve karega
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        return convertToDto(savedVehicle, owner.getName());
    }

    @Override
    public VehicleResponseDto updateVehicle(String vehicleId, VehicleRequestDto request, String userId) {

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle nahi mila"));

        // 🔒 Authorize - sirf owner ya admin update kar sakta hai
        if (!vehicle.getOwnerId().equals(userId)) {
            User user = userRepository.findById(userId).orElseThrow();
            if (!user.getRole().isAdmin()) {
                throw new RuntimeException("Aap sirf apne vehicles update kar sakte ho!");
            }
        }

        // ✏️ Update fields
        vehicle.setVehicleName(request.getVehicleName());
        vehicle.setVehicleNumber(request.getVehicleNumber());
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setModelYear(request.getModelYear());
        vehicle.setFuelType(request.getFuelType());
        vehicle.setTransmissionType(request.getTransmissionType());
        vehicle.setPricePerDay(request.getPricePerDay());
        vehicle.setPricePerWeek(request.getPricePerWeek());
        vehicle.setPricePerMonth(request.getPricePerMonth());
        vehicle.setDescription(request.getDescription());
        vehicle.setImageUrls(request.getImageUrls());
        vehicle.setSeatingCapacity(request.getSeatingCapacity());
        vehicle.setLocation(request.getLocation());
        vehicle.setUpdatedAt(LocalDateTime.now());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        User owner = userRepository.findById(updatedVehicle.getOwnerId()).orElse(null);
        String ownerName = owner != null ? owner.getName() : "Unknown";

        return convertToDto(updatedVehicle, ownerName);
    }

    @Override
    public boolean deleteVehicle(String vehicleId, String userId) {

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle nahi mila"));

        // 🔒 Sirf owner ya admin delete kar sakta hai
        if (!vehicle.getOwnerId().equals(userId)) {
            User user = userRepository.findById(userId).orElseThrow();
            if (!user.getRole().isAdmin()) {
                throw new RuntimeException("Aap sirf apne vehicles delete kar sakte ho!");
            }
        }

        vehicleRepository.delete(vehicle);
        return true;
    }

    @Override
    public List<VehicleResponseDto> getAllVehicles(
            VehicleType vehicleType,
            FuelType fuelType,
            Double minPrice,
            Double maxPrice,
            String location) {

        List<Vehicle> vehicles = vehicleRepository.findAllAvailableVehicles();

        // 🔍 Filters apply karo
        List<Vehicle> filtered = vehicles.stream()
                .filter(v -> v.isApprovedByAdmin())  // Sirf approved vehicles dikhao
                .filter(v -> vehicleType == null || v.getVehicleType() == vehicleType)
                .filter(v -> fuelType == null || v.getFuelType() == fuelType)
                .filter(v -> minPrice == null || v.getPricePerDay() >= minPrice)
                .filter(v -> maxPrice == null || v.getPricePerDay() <= maxPrice)
                .filter(v -> location == null ||
                        (v.getLocation() != null && v.getLocation().toLowerCase().contains(location.toLowerCase())))
                .collect(Collectors.toList());

        return filtered.stream()
                .map(v -> {
                    User owner = userRepository.findById(v.getOwnerId()).orElse(null);
                    return convertToDto(v, owner != null ? owner.getName() : "Unknown");
                })
                .collect(Collectors.toList());
    }

    @Override
    public VehicleResponseDto getVehicleById(String vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle nahi mila"));

        User owner = userRepository.findById(vehicle.getOwnerId()).orElse(null);
        return convertToDto(vehicle, owner != null ? owner.getName() : "Unknown");
    }

    @Override
    public List<VehicleResponseDto> getVehiclesByOwner(String ownerId) {
        List<Vehicle> vehicles = vehicleRepository.findByOwnerId(ownerId);

        User owner = userRepository.findById(ownerId).orElse(null);
        String ownerName = owner != null ? owner.getName() : "Unknown";

        return vehicles.stream()
                .map(v -> convertToDto(v, ownerName))
                .collect(Collectors.toList());
    }

    @Override
    public VehicleResponseDto updateVehicleStatus(String vehicleId, VehicleStatus status, String userId) {

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle nahi mila"));

        // 🔒 Sirf owner ya admin status change kar sakta hai
        if (!vehicle.getOwnerId().equals(userId)) {
            User user = userRepository.findById(userId).orElseThrow();
            if (!user.getRole().isAdmin()) {
                throw new RuntimeException("Aap sirf apne vehicles ki status change kar sakte ho!");
            }
        }

        vehicle.setStatus(status);
        vehicle.setAvailableForBooking(status == VehicleStatus.AVAILABLE);
        vehicle.setUpdatedAt(LocalDateTime.now());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        User owner = userRepository.findById(updatedVehicle.getOwnerId()).orElse(null);
        return convertToDto(updatedVehicle, owner != null ? owner.getName() : "Unknown");
    }

    @Override
    public VehicleResponseDto approveVehicle(String vehicleId, boolean approve, String rejectionReason) {

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle nahi mila"));

        vehicle.setApprovedByAdmin(approve);
        if (!approve) {
            vehicle.setRejectionReason(rejectionReason);
        }
        vehicle.setUpdatedAt(LocalDateTime.now());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        User owner = userRepository.findById(updatedVehicle.getOwnerId()).orElse(null);
        return convertToDto(updatedVehicle, owner != null ? owner.getName() : "Unknown");
    }

    @Override
    public List<VehicleResponseDto> getPendingApprovalVehicles() {
        List<Vehicle> pendingVehicles = vehicleRepository.findByIsApprovedByAdminFalse();

        return pendingVehicles.stream()
                .map(v -> {
                    User owner = userRepository.findById(v.getOwnerId()).orElse(null);
                    return convertToDto(v, owner != null ? owner.getName() : "Unknown");
                })
                .collect(Collectors.toList());
    }

    // 🔧 Helper method - Convert Entity to DTO
    private VehicleResponseDto convertToDto(Vehicle vehicle, String ownerName) {
        return VehicleResponseDto.builder()
                .id(vehicle.getId())
                .vehicleName(vehicle.getVehicleName())
                .vehicleNumber(vehicle.getVehicleNumber())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .vehicleType(vehicle.getVehicleType())
                .modelYear(vehicle.getModelYear())
                .fuelType(vehicle.getFuelType())
                .transmissionType(vehicle.getTransmissionType())
                .pricePerDay(vehicle.getPricePerDay())
                .pricePerWeek(vehicle.getPricePerWeek())
                .pricePerMonth(vehicle.getPricePerMonth())
                .status(vehicle.getStatus())
                .description(vehicle.getDescription())
                .imageUrls(vehicle.getImageUrls())
                .seatingCapacity(vehicle.getSeatingCapacity())
                .location(vehicle.getLocation())
                .ownerName(ownerName)
                .isApprovedByAdmin(vehicle.isApprovedByAdmin())
                .build();
    }
}