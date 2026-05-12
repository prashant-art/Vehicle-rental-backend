package com.vehicle_rental_system.rental.service;

import com.vehicle_rental_system.rental.dto.response.BookingResponseDto;
import com.vehicle_rental_system.rental.dto.response.VehicleResponseDto;

import java.util.List;
import java.util.Map;

public interface OwnerService {

    // 🚗 Owner ke saare vehicles
    List<VehicleResponseDto> getMyVehicles(String ownerId);

    // 📝 Owner ki vehicles ki saari bookings
    List<BookingResponseDto> getMyVehicleBookings(String ownerId);

    // 📊 Owner ka dashboard stats
    Map<String, Object> getOwnerStats(String ownerId);

    // 🚗 Vehcile ki booking history
    List<BookingResponseDto> getVehicleBookingHistory(String vehicleId, String ownerId);
}