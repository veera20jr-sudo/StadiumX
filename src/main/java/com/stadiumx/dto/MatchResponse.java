package com.stadiumx.dto;

import com.stadiumx.enums.MatchStatus;

import java.time.LocalDateTime;

public record MatchResponse(

        Long id,

        Long stadiumId,
        String stadiumName,

        Long homeTeamId,
        String homeTeamName,

        Long awayTeamId,
        String awayTeamName,

        LocalDateTime matchDateTime,

        MatchStatus status

) {
}
