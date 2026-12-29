package com.stadiumx.dto;

public record MatchSeatGenerationResponse(

        Long matchId,

        int generatedSeats,

        int totalSeats

) {
}
