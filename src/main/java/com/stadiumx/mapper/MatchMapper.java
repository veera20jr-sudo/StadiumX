package com.stadiumx.mapper;

import com.stadiumx.dto.MatchResponse;
import com.stadiumx.entity.Match;

public class MatchMapper {

    public static MatchResponse toResponse(Match match) {

        return new MatchResponse(

                match.getId(),

                match.getStadium().getId(),
                match.getStadium().getName(),

                match.getHomeTeam().getId(),
                match.getHomeTeam().getName(),

                match.getAwayTeam().getId(),
                match.getAwayTeam().getName(),

                match.getMatchDateTime(),

                match.getStatus()
        );
    }
}
