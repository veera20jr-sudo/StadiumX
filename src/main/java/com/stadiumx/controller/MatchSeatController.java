package com.stadiumx.controller;

import com.stadiumx.dto.MatchSeatGenerationRequest;
import com.stadiumx.dto.MatchSeatGenerationResponse;
import com.stadiumx.dto.MatchSeatResponse;

import com.stadiumx.enums.SeatStatus;
import com.stadiumx.service.MatchSeatService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/seats")
@Validated
public class MatchSeatController {

    private final MatchSeatService matchSeatService;

    public MatchSeatController(MatchSeatService matchSeatService) {
        this.matchSeatService = matchSeatService;
    }

    @PostMapping("/generate")
    public ResponseEntity<MatchSeatGenerationResponse> generateMatchSeats(
            @PathVariable @Positive Long matchId,
            @Valid @RequestBody MatchSeatGenerationRequest request
    ) {

        MatchSeatGenerationResponse response =
                matchSeatService.generateMatchSeats(matchId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<MatchSeatResponse>> getMatchSeats(
            @PathVariable @Positive Long matchId,
            @RequestParam(required = false) SeatStatus status
    ) {

        List<MatchSeatResponse> seats;

        if (status == null) {
            seats = matchSeatService.getMatchSeats(matchId);
        } else {
            seats = matchSeatService.getMatchSeatsByStatus(
                    matchId,
                    status
            );
        }

        return ResponseEntity.ok(seats);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countMatchSeats(
            @PathVariable @Positive Long matchId,
            @RequestParam SeatStatus status
    ) {

        long count =
                matchSeatService.countMatchSeatsByStatus(
                        matchId,
                        status
                );

        return ResponseEntity.ok(count);
    }
}