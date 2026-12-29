package com.stadiumx.mapper;

import com.stadiumx.dto.TeamRequest;
import com.stadiumx.dto.TeamResponse;
import com.stadiumx.entity.Team;

public class TeamMapper {

    public static Team toEntity(TeamRequest request) {

        return new Team(
                request.name(),
                request.shortName(),
                request.country()
        );
    }

    public static TeamResponse toResponse(Team team) {

        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getShortName(),
                team.getCountry()
        );
    }
}
