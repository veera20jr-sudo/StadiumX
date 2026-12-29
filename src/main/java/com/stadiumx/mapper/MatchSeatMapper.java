package com.stadiumx.mapper;

import com.stadiumx.dto.MatchSeatResponse;
import com.stadiumx.entity.MatchSeat;

public final class MatchSeatMapper {

    private MatchSeatMapper() {
    }

    public static MatchSeatResponse toResponse(MatchSeat matchSeat) {

        return new MatchSeatResponse(
                matchSeat.getId(),
                matchSeat.getMatch().getId(),
                matchSeat.getSeat().getId(),
                matchSeat.getSeat().getSection().getName(),
                matchSeat.getSeat().getRowLabel(),
                matchSeat.getSeat().getSeatNumber(),
                matchSeat.getStatus(),
                matchSeat.getPrice()
        );
    }
}
