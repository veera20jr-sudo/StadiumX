package com.stadiumx.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreateBookingRequest(

        @NotNull(message = "Match ID is required")
        @Positive(message = "Match ID must be positive")
        Long matchId,

        @NotEmpty(message = "Select at least one seat")
        List<@NotNull @Positive Long> matchSeatIds

) {
}
