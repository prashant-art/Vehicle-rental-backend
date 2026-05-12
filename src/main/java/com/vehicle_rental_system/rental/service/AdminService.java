package com.vehicle_rental_system.rental.service;

import com.vehicle_rental_system.rental.dto.response.BookingResponseDto;
import com.vehicle_rental_system.rental.dto.response.VehicleResponseDto;
import com.vehicle_rental_system.rental.model.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface AdminService {

    // 👥 User management
    List<User> getAllUsers();
    User getUserById(String userId);
    User updateUserStatus(String userId, boolean isActive);
    boolean deleteUser(String userId);

    // 📊 Dashboard statistics
    Map<String, Object> getDashboardStats();

    // 🚗 All vehicles (including unapproved)
    List<VehicleResponseDto> getAllVehiclesAdmin();

    // 📝 All bookings
    List<BookingResponseDto> getAllBookings();

    // 📈 Revenue analytics
    Map<String, Object> getRevenueAnalytics();

    // 🏢 Role-specific user counts
    long getCustomerCount();
    long getOwnerCount();
}