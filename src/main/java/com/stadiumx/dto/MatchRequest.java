package com.stadiumx.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record MatchRequest(

        @NotNull(message = "Stadium ID is required")
        Long stadiumId,

        @NotNull(message = "Home team ID is required")
        Long homeTeamId,

        @NotNull(message = "Away team ID is required")
        Long awayTeamId,

        @NotNull(message = "Match date and time are required")
        @Future(message = "Match date must be in the future")
        LocalDateTime matchDateTime

) {
}
