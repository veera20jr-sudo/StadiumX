package com.stadiumx.service;

import com.stadiumx.dto.MatchSeatGenerationRequest;
import com.stadiumx.dto.MatchSeatGenerationResponse;
import com.stadiumx.dto.MatchSeatResponse;

import com.stadiumx.entity.Match;
import com.stadiumx.entity.MatchSeat;
import com.stadiumx.entity.Seat;

import com.stadiumx.enums.SeatStatus;

import com.stadiumx.mapper.MatchSeatMapper;

import com.stadiumx.repository.MatchRepository;
import com.stadiumx.repository.MatchSeatRepository;
import com.stadiumx.repository.SeatRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MatchSeatService {

    private final MatchRepository matchRepository;
    private final SeatRepository seatRepository;
    private final MatchSeatRepository matchSeatRepository;

    public MatchSeatService(
            MatchRepository matchRepository,
            SeatRepository seatRepository,
            MatchSeatRepository matchSeatRepository
    ) {
        this.matchRepository = matchRepository;
        this.seatRepository = seatRepository;
        this.matchSeatRepository = matchSeatRepository;
    }

    @Transactional
    public MatchSeatGenerationResponse generateMatchSeats(
            Long matchId,
            MatchSeatGenerationRequest request
    ) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Match not found with ID: " + matchId
                        )
                );

        Long stadiumId = match.getStadium().getId();

        List<Seat> stadiumSeats =
                seatRepository.findBySection_Stadium_Id(stadiumId);

        if (stadiumSeats.isEmpty()) {
            throw new IllegalArgumentException(
                    "No physical seats found for stadium ID: "
                            + stadiumId
            );
        }

        List<MatchSeat> existingMatchSeats =
                matchSeatRepository.findByMatch_Id(matchId);

        if (!existingMatchSeats.isEmpty()) {
            throw new IllegalArgumentException(
                    "Match seats have already been generated for match ID: "
                            + matchId
            );
        }

        List<MatchSeat> matchSeats = new ArrayList<>();

        for (Seat seat : stadiumSeats) {

            MatchSeat matchSeat = new MatchSeat(
                    match,
                    seat,
                    request.price()
            );

            matchSeats.add(matchSeat);
        }

        matchSeatRepository.saveAll(matchSeats);

        return new MatchSeatGenerationResponse(
                matchId,
                matchSeats.size(),
                matchSeats.size()
        );
    }

    @Transactional(readOnly = true)
    public List<MatchSeatResponse> getMatchSeats(Long matchId) {

        validateMatchExists(matchId);

        return matchSeatRepository.findByMatch_Id(matchId)
                .stream()
                .map(MatchSeatMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MatchSeatResponse> getMatchSeatsByStatus(
            Long matchId,
            SeatStatus status
    ) {

        validateMatchExists(matchId);

        return matchSeatRepository
                .findByMatch_IdAndStatus(matchId, status)
                .stream()
                .map(MatchSeatMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countMatchSeatsByStatus(
            Long matchId,
            SeatStatus status
    ) {

        validateMatchExists(matchId);

        return matchSeatRepository.countByMatch_IdAndStatus(
                matchId,
                status
        );
    }

    private void validateMatchExists(Long matchId) {

        if (!matchRepository.existsById(matchId)) {
            throw new IllegalArgumentException(
                    "Match not found with ID: " + matchId
            );
        }
    }
}
