package com.stadiumx.repository;

import com.stadiumx.entity.Match;
import com.stadiumx.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MatchRepository
        extends JpaRepository<Match, Long> {

    List<Match> findByStadium_Id(Long stadiumId);

    List<Match> findByStatus(MatchStatus status);

    List<Match> findByHomeTeam_IdOrAwayTeam_Id(
            Long homeTeamId,
            Long awayTeamId
    );

    List<Match> findByStatusAndMatchDateTimeAfterOrderByMatchDateTimeAsc(
            MatchStatus status,
            LocalDateTime dateTime
    );
}