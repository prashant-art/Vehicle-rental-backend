package com.vehicle_rental_system.rental.util;

import com.vehicle_rental_system.rental.model.enums.RentalType;

public class PriceCalculator {

    // 💰 Total price calculate karna based on rental type and duration
    public static Double calculateTotalPrice(Double pricePerDay,
                                             Double pricePerWeek,
                                             Double pricePerMonth,
                                             RentalType rentalType,
                                             Integer duration) {

        if (rentalType == null || duration == null || duration <= 0) {
            return 0.0;
        }

        switch (rentalType) {
            case WEEKLY:
                return pricePerWeek != null ? pricePerWeek * duration : 0.0;
            case MONTHLY:
                return pricePerMonth != null ? pricePerMonth * duration : 0.0;
            default:  // DAILY
                return pricePerDay != null ? pricePerDay * duration : 0.0;
        }
    }

    // 💰 End date calculate karna
    public static java.time.LocalDateTime calculateEndDate(java.time.LocalDateTime startDate,
                                                           RentalType rentalType,
                                                           Integer duration) {
        if (startDate == null || rentalType == null || duration == null) {
            return null;
        }

        switch (rentalType) {
            case WEEKLY:
                return startDate.plusWeeks(duration);
            case MONTHLY:
                return startDate.plusMonths(duration);
            default:  // DAILY
                return startDate.plusDays(duration);
        }
    }

    // 🏷️ Get price based on rental type
    public static Double getPriceByRentalType(Double pricePerDay,
                                              Double pricePerWeek,
                                              Double pricePerMonth,
                                              RentalType rentalType) {
        switch (rentalType) {
            case WEEKLY:
                return pricePerWeek;
            case MONTHLY:
                return pricePerMonth;
            default:
                return pricePerDay;
        }
    }

    // 📊 Discount calculate karna (long duration ke liye)
    public static Double applyLongDurationDiscount(Double totalPrice, int duration, RentalType rentalType) {
        if (totalPrice == null || totalPrice <= 0) return 0.0;

        double discount = 0.0;

        // Weekly rental for 4+ weeks - 10% discount
        if (rentalType == RentalType.WEEKLY && duration >= 4) {
            discount = totalPrice * 0.10;
        }

        // Monthly rental for 3+ months - 15% discount
        if (rentalType == RentalType.MONTHLY && duration >= 3) {
            discount = totalPrice * 0.15;
        }

        // Daily rental for 7+ days - 5% discount
        if (rentalType == RentalType.DAILY && duration >= 7) {
            discount = totalPrice * 0.05;
        }

        return totalPrice - discount;
    }
}