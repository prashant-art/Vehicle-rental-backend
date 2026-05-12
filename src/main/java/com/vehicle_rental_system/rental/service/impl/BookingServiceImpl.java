package com.vehicle_rental_system.rental.service.impl;

import com.vehicle_rental_system.rental.dto.request.BookingRequestDto;
import com.vehicle_rental_system.rental.dto.response.BookingResponseDto;
import com.vehicle_rental_system.rental.model.enums.BookingStatus;
import com.vehicle_rental_system.rental.model.enums.PaymentStatus;
import com.vehicle_rental_system.rental.model.enums.RentalType;
import com.vehicle_rental_system.rental.model.enums.VehicleStatus;
import com.vehicle_rental_system.rental.model.Booking;
import com.vehicle_rental_system.rental.model.User;
import com.vehicle_rental_system.rental.model.Vehicle;
import com.vehicle_rental_system.rental.repository.BookingRepository;
import com.vehicle_rental_system.rental.repository.UserRepository;
import com.vehicle_rental_system.rental.repository.VehicleRepository;
import com.vehicle_rental_system.rental.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public BookingResponseDto createBooking(BookingRequestDto request, String userId) {

        // 🚗 Vehicle exist karta hai ya nahi
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle nahi mila"));

        // ✅ Vehicle available hai ya nahi
        if (!vehicle.isAvailableForBooking() || vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new RuntimeException("Vehicle available nahi hai bhai! Kuch aur dekh lo.");
        }

        // ✅ Admin ne approve kiya hai ya nahi
        if (!vehicle.isApprovedByAdmin()) {
            throw new RuntimeException("Vehicle abhi admin approve nahi kiya. Thoda wait karo.");
        }

        // ⏰ Check conflict - is time koi aur book to nahi kar raha
        LocalDateTime endDate = calculateEndDate(request.getStartDate(), request.getRentalType(), request.getRentalDuration());

        if (!isVehicleAvailable(request.getVehicleId(), request.getStartDate(), endDate)) {
            throw new RuntimeException("Ye time pe vehicle already booked hai! Koi aur date select karo.");
        }

        // 💰 Calculate total price
        Double pricePerUnit = getPriceByRentalType(vehicle, request.getRentalType());
        Double totalAmount = pricePerUnit * request.getRentalDuration();

        // 📝 Booking create karna
        Booking booking = Booking.builder()
                .userId(userId)
                .vehicleId(request.getVehicleId())
                .rentalType(request.getRentalType())
                .rentalDuration(request.getRentalDuration())
                .startDate(request.getStartDate())
                .endDate(endDate)
                .pricePerUnit(pricePerUnit)
                .totalAmount(totalAmount)
                .bookingStatus(BookingStatus.PENDING)  // Initially pending
                .paymentStatus(PaymentStatus.PENDING)  // Payment pending
                .bookingDate(LocalDateTime.now())
                .customerNote(request.getCustomerNote())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        // 🎉 Response bhejna
        return convertToDto(savedBooking);
    }

    @Override
    public List<BookingResponseDto> getUserBookings(String userId) {
        List<Booking> bookings = bookingRepository.findByUserId(userId);
        return bookings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponseDto> getVehicleBookings(String vehicleId) {
        List<Booking> bookings = bookingRepository.findByVehicleId(vehicleId);
        return bookings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponseDto getBookingById(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking nahi mila"));
        return convertToDto(booking);
    }

    @Override
    public BookingResponseDto cancelBooking(String bookingId, String userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking nahi mila"));

        // 🔒 Sirf customer ya admin cancel kar sakta hai
        if (!booking.getUserId().equals(userId)) {
            User user = userRepository.findById(userId).orElseThrow();
            if (!user.getRole().isAdmin()) {
                throw new RuntimeException("Aap sirf apni bookings cancel kar sakte ho!");
            }
        }

        // ✅ Check karo cancel ho sakti hai ya nahi
        if (!booking.isCancellable()) {
            throw new RuntimeException("Ye booking cancel nahi kar sakte! Already active ya complete hai.");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        booking.setCancelledDate(LocalDateTime.now());

        // 🚗 Vehicle ko available kar do
        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId()).orElse(null);
        if (vehicle != null) {
            vehicle.setAvailableForBooking(true);
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.save(vehicle);
        }

        Booking updatedBooking = bookingRepository.save(booking);
        return convertToDto(updatedBooking);
    }

    @Override
    public BookingResponseDto approveBooking(String bookingId, String userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking nahi mila"));

        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle nahi mila"));

        // 🔒 Sirf owner ya admin approve kar sakta hai
        if (!vehicle.getOwnerId().equals(userId)) {
            User user = userRepository.findById(userId).orElseThrow();
            if (!user.getRole().isAdmin()) {
                throw new RuntimeException("Aap sirf apne vehicles ki bookings approve kar sakte ho!");
            }
        }

        booking.setBookingStatus(BookingStatus.CONFIRMED);
        booking.setApprovedDate(LocalDateTime.now());

        // 🚗 Vehicle ko booked mark kar do
        vehicle.setAvailableForBooking(false);
        vehicle.setStatus(VehicleStatus.BOOKED);
        vehicleRepository.save(vehicle);

        Booking updatedBooking = bookingRepository.save(booking);
        return convertToDto(updatedBooking);
    }

    @Override
    public BookingResponseDto completeBooking(String bookingId, String userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking nahi mila"));

        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle nahi mila"));

        // 🔒 Sirf owner ya admin complete kar sakta hai
        if (!vehicle.getOwnerId().equals(userId)) {
            User user = userRepository.findById(userId).orElseThrow();
            if (!user.getRole().isAdmin()) {
                throw new RuntimeException("Aap sirf apne vehicles ki bookings complete kar sakte ho!");
            }
        }

        booking.setBookingStatus(BookingStatus.COMPLETED);

        // 🚗 Vehicle wapas available kar do
        vehicle.setAvailableForBooking(true);
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        vehicleRepository.save(vehicle);

        Booking updatedBooking = bookingRepository.save(booking);
        return convertToDto(updatedBooking);
    }

    @Override
    public List<BookingResponseDto> getBookingsByStatus(BookingStatus status) {
        List<Booking> bookings = bookingRepository.findByBookingStatus(status);
        return bookings.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isVehicleAvailable(String vehicleId, LocalDateTime startDate, LocalDateTime endDate) {

        // Check karo is time period mein koi conflicting booking hai ya nahi
        List<Booking> conflictingBookings = bookingRepository
                .findByVehicleIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        vehicleId, endDate, startDate);

        // Sirf confirmed aur active bookings count karo (pending/cancelled ignore)
        long activeConflicts = conflictingBookings.stream()
                .filter(b -> b.getBookingStatus() == BookingStatus.CONFIRMED ||
                        b.getBookingStatus() == BookingStatus.ACTIVE)
                .count();

        return activeConflicts == 0;
    }

    // 🔧 Helper Methods

    private LocalDateTime calculateEndDate(LocalDateTime startDate, RentalType rentalType, Integer duration) {
        switch (rentalType) {
            case WEEKLY:
                return startDate.plusWeeks(duration);
            case MONTHLY:
                return startDate.plusMonths(duration);
            default:
                return startDate.plusDays(duration);
        }
    }

    private Double getPriceByRentalType(Vehicle vehicle, RentalType rentalType) {
        switch (rentalType) {
            case WEEKLY:
                return vehicle.getPricePerWeek();
            case MONTHLY:
                return vehicle.getPricePerMonth();
            default:
                return vehicle.getPricePerDay();
        }
    }

    private BookingResponseDto convertToDto(Booking booking) {

        Vehicle vehicle = vehicleRepository.findById(booking.getVehicleId()).orElse(null);
        User customer = userRepository.findById(booking.getUserId()).orElse(null);

        String vehicleName = vehicle != null ? vehicle.getVehicleName() : "Unknown";
        String vehicleImage = (vehicle != null && vehicle.getImageUrls() != null && !vehicle.getImageUrls().isEmpty())
                ? vehicle.getImageUrls().get(0) : null;
        String customerName = customer != null ? customer.getName() : "Unknown";
        String customerPhone = customer != null ? customer.getPhoneNumber() : "Unknown";

        return BookingResponseDto.builder()
                .id(booking.getId())
                .vehicleId(booking.getVehicleId())
                .vehicleName(vehicleName)
                .vehicleImageUrl(vehicleImage)
                .rentalType(booking.getRentalType())
                .rentalDuration(booking.getRentalDuration())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .pricePerUnit(booking.getPricePerUnit())
                .totalAmount(booking.getTotalAmount())
                .bookingStatus(booking.getBookingStatus())
                .paymentStatus(booking.getPaymentStatus())
                .bookingDate(booking.getBookingDate())
                .customerName(customerName)
                .customerPhone(customerPhone)
                .build();
    }
}