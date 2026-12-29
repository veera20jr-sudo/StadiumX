package com.stadiumx.dto;

import com.stadiumx.enums.PaymentMethod;
import com.stadiumx.enums.PaymentStatus;
import com.stadiumx.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(

        Long paymentId,

        Long bookingId,

        BigDecimal amount,

        PaymentMethod paymentMethod,

        PaymentStatus paymentStatus,

        BookingStatus bookingStatus,

        LocalDateTime createdAt

) {
}