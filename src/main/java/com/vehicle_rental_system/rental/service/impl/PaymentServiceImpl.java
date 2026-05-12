package com.vehicle_rental_system.rental.service.impl;

import com.vehicle_rental_system.rental.dto.request.PaymentRequestDto;
import com.vehicle_rental_system.rental.dto.response.PaymentResponseDto;
import com.vehicle_rental_system.rental.model.enums.PaymentStatus;
import com.vehicle_rental_system.rental.model.Booking;
import com.vehicle_rental_system.rental.repository.BookingRepository;
import com.vehicle_rental_system.rental.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private BookingRepository bookingRepository;

    @Override
    public PaymentResponseDto processPayment(PaymentRequestDto request, String userId) {

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking nahi mili"));

        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("Aap sirf apni bookings ka payment kar sakte ho!");
        }

        if (booking.getPaymentStatus() == PaymentStatus.PAID) {
            return PaymentResponseDto.dummySuccess(
                    booking.getId(),
                    booking.getTotalAmount(),
                    request.getPaymentMethod()
            );
        }

        // ✅ Sirf payment status update karo
        booking.setPaymentStatus(PaymentStatus.PAID);
        booking.setPaymentId("PAY_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 10000));
        booking.setPaymentDate(LocalDateTime.now());

        // ❌ Booking status change MAT karo - Owner approve karega

        bookingRepository.save(booking);

        return PaymentResponseDto.dummySuccess(
                booking.getId(),
                booking.getTotalAmount(),
                request.getPaymentMethod()
        );
    }

    @Override
    public PaymentResponseDto getPaymentStatus(String bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking nahi mili"));

        boolean isPaid = booking.getPaymentStatus() == PaymentStatus.PAID;

        return PaymentResponseDto.builder()
                .success(isPaid)
                .message(isPaid ? "✅ Payment ho chuka hai! Owner approval pending hai." : "⏳ Payment pending hai")
                .paymentId(booking.getPaymentId())
                .bookingId(bookingId)
                .amount(booking.getTotalAmount())
                .paymentDate(booking.getPaymentDate() != null ? booking.getPaymentDate().toString() : null)
                .build();
    }
}