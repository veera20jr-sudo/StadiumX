package com.stadiumx.controller;

import com.stadiumx.dto.MatchRequest;
import com.stadiumx.dto.MatchResponse;
import com.stadiumx.enums.MatchStatus;
import com.stadiumx.service.MatchService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    // CREATE MATCH
    @PostMapping
    public ResponseEntity<MatchResponse> createMatch(
            @Valid @RequestBody MatchRequest request) {

        MatchResponse response = matchService.createMatch(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL MATCHES
    @GetMapping
    public ResponseEntity<List<MatchResponse>> getAllMatches() {

        return ResponseEntity.ok(
                matchService.getAllMatches()
        );
    }

    // GET UPCOMING MATCHES
    @GetMapping("/upcoming")
    public ResponseEntity<List<MatchResponse>> getUpcomingMatches() {

        return ResponseEntity.ok(
                matchService.getUpcomingMatches()
        );
    }

    // GET MATCHES BY STADIUM
    @GetMapping("/stadium/{stadiumId}")
    public ResponseEntity<List<MatchResponse>> getMatchesByStadium(
            @PathVariable Long stadiumId) {

        return ResponseEntity.ok(
                matchService.getMatchesByStadium(stadiumId)
        );
    }

    // GET MATCHES BY TEAM
    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<MatchResponse>> getMatchesByTeam(
            @PathVariable Long teamId) {

        return ResponseEntity.ok(
                matchService.getMatchesByTeam(teamId)
        );
    }

    // GET MATCHES BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<List<MatchResponse>> getMatchesByStatus(
            @PathVariable MatchStatus status) {

        return ResponseEntity.ok(
                matchService.getMatchesByStatus(status)
        );
    }

    // GET MATCH BY ID
    @GetMapping("/{id}")
    public ResponseEntity<MatchResponse> getMatchById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                matchService.getMatchById(id)
        );
    }
}
