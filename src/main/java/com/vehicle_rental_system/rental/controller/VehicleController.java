package com.vehicle_rental_system.rental.controller;

import com.vehicle_rental_system.rental.dto.request.VehicleRequestDto;
import com.vehicle_rental_system.rental.dto.response.ApiResponseDto;
import com.vehicle_rental_system.rental.dto.response.VehicleResponseDto;
import com.vehicle_rental_system.rental.model.enums.FuelType;
import com.vehicle_rental_system.rental.model.enums.VehicleStatus;
import com.vehicle_rental_system.rental.model.enums.VehicleType;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.repository.UserRepository;
import com.vehicle_rental_system.rental.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private UserRepository userRepository;  // ✅ Add this

    // ✅ Fixed - Email se user ID fetch karega
    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();  // Email from JWT

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User nahi mila with email: " + email));

        return user.getId();  // Return actual MongoDB _id
    }

    // 🚗 Get all vehicles with filters (PUBLIC)
    @GetMapping("/public/all")
    public ResponseEntity<ApiResponseDto<List<VehicleResponseDto>>> getAllVehicles(
            @RequestParam(required = false) VehicleType vehicleType,
            @RequestParam(required = false) FuelType fuelType,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String location) {

        List<VehicleResponseDto> vehicles = vehicleService.getAllVehicles(
                vehicleType, fuelType, minPrice, maxPrice, location);

        return ResponseEntity.ok(
                ApiResponseDto.success("Mil gaye " + vehicles.size() + " vehicles", vehicles)
        );
    }

    // 🔍 Get single vehicle by ID
    @GetMapping("/public/{vehicleId}")
    public ResponseEntity<ApiResponseDto<VehicleResponseDto>> getVehicleById(
            @PathVariable String vehicleId) {

        VehicleResponseDto vehicle = vehicleService.getVehicleById(vehicleId);
        return ResponseEntity.ok(
                ApiResponseDto.success("Vehicle mil gaya", vehicle)
        );
    }

    // ➕ Add new vehicle (Owner/Admin only)
    @PostMapping("/add")
    public ResponseEntity<ApiResponseDto<VehicleResponseDto>> addVehicle(
            @Valid @RequestBody VehicleRequestDto request) {

        try {
            String userId = getCurrentUserId();  // ✅ Ab sahi ID milega
            System.out.println("Adding vehicle for userId: " + userId);  // Debug ke liye
            VehicleResponseDto vehicle = vehicleService.addVehicle(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDto.success("Vehicle add ho gaya! Admin approve karega.", vehicle));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }

    // ✏️ Update vehicle
    @PutMapping("/{vehicleId}")
    public ResponseEntity<ApiResponseDto<VehicleResponseDto>> updateVehicle(
            @PathVariable String vehicleId,
            @Valid @RequestBody VehicleRequestDto request) {

        try {
            String userId = getCurrentUserId();
            VehicleResponseDto vehicle = vehicleService.updateVehicle(vehicleId, request, userId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Vehicle update ho gaya", vehicle)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }

    // ❌ Delete vehicle
    @DeleteMapping("/{vehicleId}")
    public ResponseEntity<ApiResponseDto<String>> deleteVehicle(
            @PathVariable String vehicleId) {

        try {
            String userId = getCurrentUserId();
            vehicleService.deleteVehicle(vehicleId, userId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Vehicle delete ho gaya", "Vehicle ID: " + vehicleId)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }

    // 🔄 Update vehicle status
    @PatchMapping("/{vehicleId}/status")
    public ResponseEntity<ApiResponseDto<VehicleResponseDto>> updateVehicleStatus(
            @PathVariable String vehicleId,
            @RequestParam VehicleStatus status) {

        try {
            String userId = getCurrentUserId();
            VehicleResponseDto vehicle = vehicleService.updateVehicleStatus(vehicleId, status, userId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Vehicle status change ho gaya", vehicle)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }

    // 👤 Get my vehicles (Owner ke liye)
    @GetMapping("/my-vehicles")
    public ResponseEntity<ApiResponseDto<List<VehicleResponseDto>>> getMyVehicles() {

        try {
            String userId = getCurrentUserId();
            List<VehicleResponseDto> vehicles = vehicleService.getVehiclesByOwner(userId);
            return ResponseEntity.ok(
                    ApiResponseDto.success("Aapki " + vehicles.size() + " vehicles", vehicles)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }
    }
}