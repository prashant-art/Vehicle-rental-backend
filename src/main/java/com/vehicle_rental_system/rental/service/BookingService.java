package com.vehicle_rental_system.rental.service;

import com.vehicle_rental_system.rental.dto.request.BookingRequestDto;
import com.vehicle_rental_system.rental.dto.response.BookingResponseDto;
import com.vehicle_rental_system.rental.model.enums.BookingStatus;

import java.util.List;

public interface BookingService {

    // 📝 Naya booking request create karna
    BookingResponseDto createBooking(BookingRequestDto request, String userId);

    // 📋 User ki saari bookings
    List<BookingResponseDto> getUserBookings(String userId);

    // 🚗 Vehicle ki saari bookings (owner/admin ke liye)
    List<BookingResponseDto> getVehicleBookings(String vehicleId);

    // 🔍 Single booking details
    BookingResponseDto getBookingById(String bookingId);

    // ❌ Cancel booking
    BookingResponseDto cancelBooking(String bookingId, String userId);

    // ✅ Approve booking (owner/admin)
    BookingResponseDto approveBooking(String bookingId, String userId);

    // 🏁 Complete booking (vehicle return ho gaya)
    BookingResponseDto completeBooking(String bookingId, String userId);

    // 📊 Status ke hisaab se bookings
    List<BookingResponseDto> getBookingsByStatus(BookingStatus status);

    // ⏰ Check conflict - kya vehicle is time available hai
    boolean isVehicleAvailable(String vehicleId, java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
}