package com.stadiumx.dto;

import java.math.BigDecimal;

public record BookingItemResponse(

        Long matchSeatId,

        Long seatId,

        BigDecimal price

) {
}
