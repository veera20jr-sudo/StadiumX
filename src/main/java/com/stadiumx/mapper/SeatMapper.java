package com.stadiumx.mapper;

import com.stadiumx.dto.SeatResponse;
import com.stadiumx.entity.Seat;

public final class SeatMapper {

    private SeatMapper() {
    }

    public static SeatResponse toResponse(Seat seat) {

        return new SeatResponse(
                seat.getId(),
                seat.getSection().getId(),
                seat.getSection().getName(),
                seat.getRowLabel(),
                seat.getSeatNumber()
        );
    }
}