package com.vehicle_rental_system.rental.service.impl;

import com.vehicle_rental_system.rental.dto.response.BookingResponseDto;
import com.vehicle_rental_system.rental.dto.response.VehicleResponseDto;
import com.vehicle_rental_system.rental.model.enums.BookingStatus;
import com.vehicle_rental_system.rental.model.enums.PaymentStatus;
import com.vehicle_rental_system.rental.model.enums.UserRole;
import com.vehicle_rental_system.rental.model.Booking;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.model.Vehicle;
import com.vehicle_rental_system.rental.repository.BookingRepository;
import com.vehicle_rental_system.rental.repository.UserRepository;
import com.vehicle_rental_system.rental.repository.VehicleRepository;
import com.vehicle_rental_system.rental.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User nahi mila"));
    }

    @Override
    public User updateUserStatus(String userId, boolean isActive) {
        User user = getUserById(userId);
        user.setActive(isActive);
        return userRepository.save(user);
    }

    @Override
    public boolean deleteUser(String userId) {
        userRepository.deleteById(userId);
        return true;
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        long totalUsers = userRepository.count();
        long totalCustomers = userRepository.countByRole(UserRole.CUSTOMER);
        long totalOwners = userRepository.countByRole(UserRole.AGENCY_OWNER);
        long totalVehicles = vehicleRepository.count();
        long totalBookings = bookingRepository.count();
        long pendingBookings = bookingRepository.findByBookingStatus(BookingStatus.PENDING).size();
        long completedBookings = bookingRepository.findByBookingStatus(BookingStatus.COMPLETED).size();

        // Paid bookings se revenue calculate
        List<Booking> paidBookings = bookingRepository.findByPaymentStatus(PaymentStatus.PAID);
        double totalRevenue = paidBookings.stream()
                .mapToDouble(Booking::getTotalAmount)
                .sum();

        stats.put("totalUsers", totalUsers);
        stats.put("totalCustomers", totalCustomers);
        stats.put("totalOwners", totalOwners);
        stats.put("totalVehicles", totalVehicles);
        stats.put("totalBookings", totalBookings);
        stats.put("pendingBookings", pendingBookings);
        stats.put("completedBookings", completedBookings);
        stats.put("totalRevenue", totalRevenue);

        return stats;
    }

    @Override
    public List<VehicleResponseDto> getAllVehiclesAdmin() {
        List<Vehicle> vehicles = vehicleRepository.findAll();

        return vehicles.stream()
                .map(v -> {
                    User owner = userRepository.findById(v.getOwnerId()).orElse(null);
                    return VehicleResponseDto.builder()
                            .id(v.getId())
                            .vehicleName(v.getVehicleName())
                            .vehicleNumber(v.getVehicleNumber())
                            .brand(v.getBrand())
                            .model(v.getModel())
                            .vehicleType(v.getVehicleType())
                            .pricePerDay(v.getPricePerDay())
                            .status(v.getStatus())
                            .location(v.getLocation())
                            .ownerName(owner != null ? owner.getName() : "Unknown")
                            .isApprovedByAdmin(v.isApprovedByAdmin())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponseDto> getAllBookings() {
        List<Booking> bookings = bookingRepository.findAll();

        return bookings.stream()
                .map(b -> {
                    Vehicle vehicle = vehicleRepository.findById(b.getVehicleId()).orElse(null);
                    User customer = userRepository.findById(b.getUserId()).orElse(null);

                    return BookingResponseDto.builder()
                            .id(b.getId())
                            .vehicleId(b.getVehicleId())
                            .vehicleName(vehicle != null ? vehicle.getVehicleName() : "Unknown")
                            .rentalType(b.getRentalType())
                            .startDate(b.getStartDate())
                            .endDate(b.getEndDate())
                            .totalAmount(b.getTotalAmount())
                            .bookingStatus(b.getBookingStatus())
                            .paymentStatus(b.getPaymentStatus())
                            .bookingDate(b.getBookingDate())
                            .customerName(customer != null ? customer.getName() : "Unknown")
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getRevenueAnalytics() {
        Map<String, Object> analytics = new HashMap<>();

        List<Booking> paidBookings = bookingRepository.findByPaymentStatus(PaymentStatus.PAID);

        double totalRevenue = paidBookings.stream()
                .mapToDouble(Booking::getTotalAmount)
                .sum();

        double averageBookingValue = paidBookings.isEmpty() ? 0 : totalRevenue / paidBookings.size();

        analytics.put("totalRevenue", totalRevenue);
        analytics.put("averageBookingValue", averageBookingValue);
        analytics.put("totalPaidBookings", paidBookings.size());
        analytics.put("totalBookings", bookingRepository.count());

        return analytics;
    }

    @Override
    public long getCustomerCount() {
        return userRepository.countByRole(UserRole.CUSTOMER);
    }

    @Override
    public long getOwnerCount() {
        return userRepository.countByRole(UserRole.AGENCY_OWNER);
    }
}