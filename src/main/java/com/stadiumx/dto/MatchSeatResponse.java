package com.stadiumx.dto;

import com.stadiumx.enums.SeatStatus;

import java.math.BigDecimal;

public record MatchSeatResponse(

        Long id,

        Long matchId,

        Long seatId,

        String sectionName,

        String rowLabel,

        Integer seatNumber,

        SeatStatus status,

        BigDecimal price

) {
}
