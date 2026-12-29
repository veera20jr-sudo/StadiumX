package com.stadiumx.service;

import com.stadiumx.dto.MatchRequest;
import com.stadiumx.dto.MatchResponse;
import com.stadiumx.entity.Match;
import com.stadiumx.entity.Stadium;
import com.stadiumx.entity.Team;
import com.stadiumx.enums.MatchStatus;
import com.stadiumx.exception.ResourceNotFoundException;
import com.stadiumx.mapper.MatchMapper;
import com.stadiumx.repository.MatchRepository;
import com.stadiumx.repository.StadiumRepository;
import com.stadiumx.repository.TeamRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final StadiumRepository stadiumRepository;
    private final TeamRepository teamRepository;

    public MatchService(
            MatchRepository matchRepository,
            StadiumRepository stadiumRepository,
            TeamRepository teamRepository) {

        this.matchRepository = matchRepository;
        this.stadiumRepository = stadiumRepository;
        this.teamRepository = teamRepository;
    }

    // CREATE MATCH
    @Transactional
    public MatchResponse createMatch(MatchRequest request) {

        if (request.homeTeamId().equals(request.awayTeamId())) {
            throw new IllegalArgumentException(
                    "Home team and away team cannot be the same"
            );
        }

        Stadium stadium = stadiumRepository
                .findById(request.stadiumId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Stadium not found with id: "
                                        + request.stadiumId()
                        )
                );

        Team homeTeam = teamRepository
                .findById(request.homeTeamId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Home team not found with id: "
                                        + request.homeTeamId()
                        )
                );

        Team awayTeam = teamRepository
                .findById(request.awayTeamId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Away team not found with id: "
                                        + request.awayTeamId()
                        )
                );

        Match match = new Match(
                stadium,
                homeTeam,
                awayTeam,
                request.matchDateTime()
        );

        Match savedMatch = matchRepository.save(match);

        return MatchMapper.toResponse(savedMatch);
    }

    // GET ALL MATCHES
    @Transactional(readOnly = true)
    public List<MatchResponse> getAllMatches() {

        return matchRepository.findAll()
                .stream()
                .map(MatchMapper::toResponse)
                .toList();
    }

    // GET MATCH BY ID
    @Transactional(readOnly = true)
    public MatchResponse getMatchById(Long id) {

        Match match = matchRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Match not found with id: " + id
                        )
                );

        return MatchMapper.toResponse(match);
    }

    // GET MATCHES BY STADIUM
    @Transactional(readOnly = true)
    public List<MatchResponse> getMatchesByStadium(Long stadiumId) {

        return matchRepository.findByStadium_Id(stadiumId)
                .stream()
                .map(MatchMapper::toResponse)
                .toList();
    }

    // GET MATCHES BY STATUS
    @Transactional(readOnly = true)
    public List<MatchResponse> getMatchesByStatus(MatchStatus status) {

        return matchRepository.findByStatus(status)
                .stream()
                .map(MatchMapper::toResponse)
                .toList();
    }

    // GET MATCHES BY TEAM
    @Transactional(readOnly = true)
    public List<MatchResponse> getMatchesByTeam(Long teamId) {

        return matchRepository
                .findByHomeTeam_IdOrAwayTeam_Id(teamId, teamId)
                .stream()
                .map(MatchMapper::toResponse)
                .toList();
    }

    // GET UPCOMING MATCHES
    @Transactional(readOnly = true)
    public List<MatchResponse> getUpcomingMatches() {

        return matchRepository
                .findByStatusAndMatchDateTimeAfterOrderByMatchDateTimeAsc(
                        MatchStatus.SCHEDULED,
                        LocalDateTime.now()
                )
                .stream()
                .map(MatchMapper::toResponse)
                .toList();
    }
}