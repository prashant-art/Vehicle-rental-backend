package com.vehicle_rental_system.rental.repository;

import com.vehicle_rental_system.rental.model.enums.FuelType;
import com.vehicle_rental_system.rental.model.enums.VehicleStatus;
import com.vehicle_rental_system.rental.model.enums.VehicleType;
import com.vehicle_rental_system.rental.model.Vehicle;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleRepository extends MongoRepository<Vehicle, String> {

    // 📋 Owner ke saare vehicles laana (Agency Owner ke liye)
    List<Vehicle> findByOwnerId(String ownerId);

    // ✅ Available vehicles ki list - jo book kar sakte hain
    List<Vehicle> findByStatusAndIsAvailableForBookingTrue(VehicleStatus status);

    // 🏍️ Type ke hisaab se vehicles (2W ya 4W)
    List<Vehicle> findByVehicleType(VehicleType vehicleType);

    // ⛽ Fuel type ke hisaab se (Petrol/Diesel/Electric)
    List<Vehicle> findByFuelType(FuelType fuelType);

    // 💰 Price range ke beech ke vehicles
    // pricePerDay >= minPrice AND pricePerDay <= maxPrice
    List<Vehicle> findByPricePerDayBetween(Double minPrice, Double maxPrice);

    // 🔍 Multiple filters ek saath (And condition)
    // Example: 2 wheeler + Petrol + Available
    List<Vehicle> findByVehicleTypeAndFuelTypeAndStatus(
            VehicleType vehicleType,
            FuelType fuelType,
            VehicleStatus status
    );

    // 🏢 Brand ke hisaab se vehicles (Honda, Toyota, etc.)
    List<Vehicle> findByBrandIgnoreCase(String brand);

    // 📍 Location ke hisaab se vehicles (city/area wise)
    List<Vehicle> findByLocationContainingIgnoreCase(String location);

    // ✅ Admin approval pending vehicles - jo abhi approve nahi huye
    List<Vehicle> findByIsApprovedByAdminFalse();

    // 🚗 Brand aur model se search
    List<Vehicle> findByBrandContainingIgnoreCaseAndModelContainingIgnoreCase(
            String brand,
            String model
    );

    // 📊 Count available vehicles (dashboard ke liye)
    long countByStatus(VehicleStatus status);

    // 🎯 Custom Query using MongoDB JSON query
    // Ye method batayega ki ek specific date range mein vehicle available hai ya nahi
    //但实际上 booking table mein check karna padega - ye sirf framework hai
    @Query("{ 'status': 'AVAILABLE', 'isAvailableForBooking': true }")
    List<Vehicle> findAllAvailableVehicles();
}