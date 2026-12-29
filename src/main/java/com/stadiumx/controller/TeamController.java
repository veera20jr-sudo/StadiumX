package com.stadiumx.controller;

import com.stadiumx.dto.TeamRequest;
import com.stadiumx.dto.TeamResponse;
import com.stadiumx.service.TeamService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    // CREATE TEAM
    @PostMapping
    public ResponseEntity<TeamResponse> createTeam(
            @Valid @RequestBody TeamRequest request) {

        TeamResponse response = teamService.createTeam(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL TEAMS
    @GetMapping
    public ResponseEntity<List<TeamResponse>> getAllTeams(
            @RequestParam(required = false) String country) {

        List<TeamResponse> teams;

        if (country != null) {
            teams = teamService.getTeamsByCountry(country);
        } else {
            teams = teamService.getAllTeams();
        }

        return ResponseEntity.ok(teams);
    }

    // SEARCH TEAMS BY NAME
    @GetMapping("/search")
    public ResponseEntity<List<TeamResponse>> searchTeams(
            @RequestParam String name) {

        return ResponseEntity.ok(
                teamService.searchTeams(name)
        );
    }

    // GET TEAM BY ID
    @GetMapping("/{id}")
    public ResponseEntity<TeamResponse> getTeamById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                teamService.getTeamById(id)
        );
    }

    // UPDATE TEAM
    @PutMapping("/{id}")
    public ResponseEntity<TeamResponse> updateTeam(
            @PathVariable Long id,
            @Valid @RequestBody TeamRequest request) {

        return ResponseEntity.ok(
                teamService.updateTeam(id, request)
        );
    }

    // DELETE TEAM
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeam(
            @PathVariable Long id) {

        teamService.deleteTeam(id);

        return ResponseEntity.noContent().build();
    }
}
