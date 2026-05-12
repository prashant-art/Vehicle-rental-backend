package com.vehicle_rental_system.rental.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtils {

    // 📅 Date formatters - Sab jagah same format use hoga
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DATE_TIME_ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // 🔄 String se LocalDateTime convert karna
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr, DATE_TIME_ISO);
        } catch (Exception e) {
            return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
        }
    }

    // 🔄 LocalDateTime se String convert karna
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    // 📊 Duration calculate karna days mein
    public static long calculateDaysDifference(LocalDateTime startDate, LocalDateTime endDate) {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    // ✅ Check karna ki start date future mein hai ya nahi
    public static boolean isFutureDate(LocalDateTime date) {
        return date != null && date.isAfter(LocalDateTime.now());
    }

    // ✅ Check karna ki start date valid hai (future mein)
    public static boolean isValidBookingDate(LocalDateTime startDate) {
        return startDate != null && startDate.isAfter(LocalDateTime.now());
    }

    // 📅 Current date time with IST (India)
    public static LocalDateTime getCurrentIST() {
        return LocalDateTime.now();  // System default - adjust according to your server
    }

    // 🔍 Check karna dates overlapping hai ya nahi (booking conflict ke liye)
    public static boolean isOverlapping(LocalDateTime start1, LocalDateTime end1,
                                        LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}