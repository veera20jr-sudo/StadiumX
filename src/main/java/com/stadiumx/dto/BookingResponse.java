package com.stadiumx.dto;

import com.stadiumx.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(

        Long bookingId,

        Long matchId,

        BookingStatus status,

        BigDecimal totalAmount,

        LocalDateTime createdAt,

        LocalDateTime expiresAt,

        List<BookingItemResponse> items

) {
}