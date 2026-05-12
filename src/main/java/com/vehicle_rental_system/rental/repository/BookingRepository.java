package com.vehicle_rental_system.rental.repository;

import com.vehicle_rental_system.rental.model.enums.BookingStatus;
import com.vehicle_rental_system.rental.model.enums.PaymentStatus;
import com.vehicle_rental_system.rental.model.Booking;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends MongoRepository<Booking, String> {

    // 👤 Ek specific customer ki saari bookings
    List<Booking> findByUserId(String userId);

    // 🚗 Ek specific vehicle ki saari bookings (history dekhne ke liye)
    List<Booking> findByVehicleId(String vehicleId);

    // 📊 Status ke hisaab se bookings (Pending/Confirmed/Completed etc.)
    List<Booking> findByBookingStatus(BookingStatus status);

    // 👤 Customer + Status combination
    // Jaise - mera PENDING bookings dekhna hai
    List<Booking> findByUserIdAndBookingStatus(String userId, BookingStatus status);

    // 🚗 Vehicle + Status
    // Jaise - meri vehicle ki ACTIVE bookings
    List<Booking> findByVehicleIdAndBookingStatus(String vehicleId, BookingStatus status);


    // 📅 Date range ke beech ki bookings (conflict check karne ke liye)
    // Ye check karega ki koi booking already hai jo is time period mein active hai
    List<Booking> findByVehicleIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            String vehicleId,
            LocalDateTime endDate,
            LocalDateTime startDate
    );

    // ⏰ Start date ke hisaab se - future ki bookings
    List<Booking> findByStartDateAfter(LocalDateTime date);

    // ⏰ End date ke hisaab se - past ki bookings
    List<Booking> findByEndDateBefore(LocalDateTime date);

    // 🔴 Active bookings (jo abhi chal rahi hain)
    // Current time ke beech mein jo bookings ho
    @Query("{ 'bookingStatus': 'ACTIVE', 'startDate': { $lte: ?0 }, 'endDate': { $gte: ?0 } }")
    List<Booking> findActiveBookingsAtTime(LocalDateTime currentTime);

    // 📊 Ek specific owner ke vehicles ki saari bookings
    // Vehicle list pehle fetch karo, phir unki bookings
    @Query("{ 'vehicleId': { $in: ?0 } }")
    List<Booking> findBookingsByVehicleIds(List<String> vehicleIds);

    // 💰 Total revenue calculate karne ke liye (PAID bookings se)
    List<Booking> findByPaymentStatus(PaymentStatus status);

    // 📈 Current month ki bookings count
    long countByBookingDateBetween(LocalDateTime start, LocalDateTime end);

    // ⚠️ Pending approvals ke liye - jispe action lena hai
    List<Booking> findByBookingStatusOrderByBookingDateAsc(BookingStatus status);
}