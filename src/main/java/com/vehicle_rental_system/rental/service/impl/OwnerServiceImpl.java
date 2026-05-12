package com.vehicle_rental_system.rental.service.impl;

import com.vehicle_rental_system.rental.dto.response.BookingResponseDto;
import com.vehicle_rental_system.rental.dto.response.VehicleResponseDto;
import com.vehicle_rental_system.rental.model.enums.BookingStatus;
import com.vehicle_rental_system.rental.model.enums.PaymentStatus;
import com.vehicle_rental_system.rental.model.Booking;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.model.Vehicle;
import com.vehicle_rental_system.rental.repository.BookingRepository;
import com.vehicle_rental_system.rental.repository.UserRepository;
import com.vehicle_rental_system.rental.repository.VehicleRepository;
import com.vehicle_rental_system.rental.service.OwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OwnerServiceImpl implements OwnerService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<VehicleResponseDto> getMyVehicles(String ownerId) {
        List<Vehicle> vehicles = vehicleRepository.findByOwnerId(ownerId);

        User owner = userRepository.findById(ownerId).orElse(null);
        String ownerName = owner != null ? owner.getName() : "Unknown";

        return vehicles.stream()
                .map(v -> VehicleResponseDto.builder()
                        .id(v.getId())
                        .vehicleName(v.getVehicleName())
                        .vehicleNumber(v.getVehicleNumber())
                        .brand(v.getBrand())
                        .model(v.getModel())
                        .vehicleType(v.getVehicleType())
                        .pricePerDay(v.getPricePerDay())
                        .pricePerWeek(v.getPricePerWeek())
                        .pricePerMonth(v.getPricePerMonth())
                        .status(v.getStatus())
                        .location(v.getLocation())
                        .ownerName(ownerName)
                        .isApprovedByAdmin(v.isApprovedByAdmin())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponseDto> getMyVehicleBookings(String ownerId) {
        // Pehle owner ke saare vehicles fetch karo
        List<Vehicle> ownerVehicles = vehicleRepository.findByOwnerId(ownerId);
        List<String> vehicleIds = ownerVehicles.stream()
                .map(Vehicle::getId)
                .collect(Collectors.toList());

        // Un vehicles ki saari bookings
        List<Booking> allBookings = bookingRepository.findAll();

        List<Booking> ownerBookings = allBookings.stream()
                .filter(b -> vehicleIds.contains(b.getVehicleId()))
                .collect(Collectors.toList());

        return ownerBookings.stream()
                .map(b -> {
                    Vehicle vehicle = vehicleRepository.findById(b.getVehicleId()).orElse(null);
                    User customer = userRepository.findById(b.getUserId()).orElse(null);

                    return BookingResponseDto.builder()
                            .id(b.getId())
                            .vehicleId(b.getVehicleId())
                            .vehicleName(vehicle != null ? vehicle.getVehicleName() : "Unknown")
                            .rentalType(b.getRentalType())
                            .rentalDuration(b.getRentalDuration())
                            .startDate(b.getStartDate())
                            .endDate(b.getEndDate())
                            .totalAmount(b.getTotalAmount())
                            .bookingStatus(b.getBookingStatus())
                            .paymentStatus(b.getPaymentStatus())
                            .bookingDate(b.getBookingDate())
                            .customerName(customer != null ? customer.getName() : "Unknown")
                            .customerPhone(customer != null ? customer.getPhoneNumber() : "Unknown")
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getOwnerStats(String ownerId) {
        Map<String, Object> stats = new HashMap<>();

        List<Vehicle> myVehicles = vehicleRepository.findByOwnerId(ownerId);
        List<String> myVehicleIds = myVehicles.stream()
                .map(Vehicle::getId)
                .collect(Collectors.toList());

        // Saari bookings mein se owner ki vehicles ki bookings filter karo
        List<Booking> allBookings = bookingRepository.findAll();
        List<Booking> myBookings = allBookings.stream()
                .filter(b -> myVehicleIds.contains(b.getVehicleId()))
                .collect(Collectors.toList());

        long totalVehicles = myVehicles.size();
        long availableVehicles = myVehicles.stream()
                .filter(v -> v.isAvailableForBooking())
                .count();
        long totalBookings = myBookings.size();
        long pendingBookings = myBookings.stream()
                .filter(b -> b.getBookingStatus() == BookingStatus.PENDING)
                .count();
        long completedBookings = myBookings.stream()
                .filter(b -> b.getBookingStatus() == BookingStatus.COMPLETED)
                .count();

        double totalRevenue = myBookings.stream()
                .filter(b -> b.getPaymentStatus() == PaymentStatus.PAID)
                .mapToDouble(Booking::getTotalAmount)
                .sum();

        stats.put("totalVehicles", totalVehicles);
        stats.put("availableVehicles", availableVehicles);
        stats.put("totalBookings", totalBookings);
        stats.put("pendingBookings", pendingBookings);
        stats.put("completedBookings", completedBookings);
        stats.put("totalRevenue", totalRevenue);

        return stats;
    }

    @Override
    public List<BookingResponseDto> getVehicleBookingHistory(String vehicleId, String ownerId) {

        // 🔒 Check karo ye vehicle is owner ki hai
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle nahi mila"));

        if (!vehicle.getOwnerId().equals(ownerId)) {
            throw new RuntimeException("Ye aapki vehicle nahi hai!");
        }

        List<Booking> bookings = bookingRepository.findByVehicleId(vehicleId);

        return bookings.stream()
                .map(b -> {
                    User customer = userRepository.findById(b.getUserId()).orElse(null);

                    return BookingResponseDto.builder()
                            .id(b.getId())
                            .vehicleId(vehicleId)
                            .vehicleName(vehicle.getVehicleName())
                            .rentalType(b.getRentalType())
                            .rentalDuration(b.getRentalDuration())
                            .startDate(b.getStartDate())
                            .endDate(b.getEndDate())
                            .totalAmount(b.getTotalAmount())
                            .bookingStatus(b.getBookingStatus())
                            .paymentStatus(b.getPaymentStatus())
                            .bookingDate(b.getBookingDate())
                            .customerName(customer != null ? customer.getName() : "Unknown")
                            .customerPhone(customer != null ? customer.getPhoneNumber() : "Unknown")
                            .build();
                })
                .collect(Collectors.toList());
    }
}