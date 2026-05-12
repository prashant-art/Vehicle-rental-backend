package com.vehicle_rental_system.rental.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponseDto {

    private boolean success;  // True = payment successful (dummy)
    private String message;  // "✅ Payment Successful - Booking confirmed!"
    private String paymentId;  // Dummy ID - "PAY_" + random number
    private String transactionId;  // Dummy transaction ID
    private String bookingId;
    private Double amount;
    private String paymentMode;  // "CARD", "UPI", "NETBANKING"
    private String paymentDate;

    // Dummy payment ke liye - Always success with message
    public static PaymentResponseDto dummySuccess(String bookingId, Double amount, String paymentMode) {
        String dummyPaymentId = "PAY_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 10000);

        return PaymentResponseDto.builder()
                .success(true)
                .message("✅ Payment Successful! Your booking is confirmed. (Demo Payment)")
                .paymentId(dummyPaymentId)
                .transactionId("TXN_" + dummyPaymentId)
                .bookingId(bookingId)
                .amount(amount)
                .paymentMode(paymentMode)
                .paymentDate(java.time.LocalDateTime.now().toString())
                .build();
    }
}