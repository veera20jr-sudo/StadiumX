package com.stadiumx.service;

import com.stadiumx.dto.TeamRequest;
import com.stadiumx.dto.TeamResponse;
import com.stadiumx.entity.Team;
import com.stadiumx.exception.DuplicateResourceException;
import com.stadiumx.exception.ResourceNotFoundException;
import com.stadiumx.mapper.TeamMapper;
import com.stadiumx.repository.TeamRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    // CREATE TEAM
    @Transactional
    public TeamResponse createTeam(TeamRequest request) {

        if (teamRepository.existsByNameIgnoreCaseAndCountryIgnoreCase(
                request.name(),
                request.country())) {

            throw new DuplicateResourceException(
                    "Team already exists"
            );
        }

        Team team = TeamMapper.toEntity(request);

        Team savedTeam = teamRepository.save(team);

        return TeamMapper.toResponse(savedTeam);
    }

    // GET ALL TEAMS
    @Transactional(readOnly = true)
    public List<TeamResponse> getAllTeams() {

        return teamRepository.findAll()
                .stream()
                .map(TeamMapper::toResponse)
                .toList();
    }

    // GET TEAM BY ID
    @Transactional(readOnly = true)
    public TeamResponse getTeamById(Long id) {

        Team team = teamRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found with id: " + id
                        )
                );

        return TeamMapper.toResponse(team);
    }

    // GET TEAMS BY COUNTRY
    @Transactional(readOnly = true)
    public List<TeamResponse> getTeamsByCountry(String country) {

        return teamRepository.findByCountryIgnoreCase(country)
                .stream()
                .map(TeamMapper::toResponse)
                .toList();
    }

    // SEARCH TEAMS BY NAME
    @Transactional(readOnly = true)
    public List<TeamResponse> searchTeams(String name) {

        return teamRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(TeamMapper::toResponse)
                .toList();
    }

    // UPDATE TEAM
    @Transactional
    public TeamResponse updateTeam(Long id, TeamRequest request) {

        Team team = teamRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found with id: " + id
                        )
                );

        boolean duplicate =
                teamRepository.existsByNameIgnoreCaseAndCountryIgnoreCase(
                        request.name(),
                        request.country()
                );

        boolean sameIdentity =
                team.getName().equalsIgnoreCase(request.name())
                        && team.getCountry().equalsIgnoreCase(request.country());

        if (duplicate && !sameIdentity) {
            throw new DuplicateResourceException(
                    "Team already exists"
            );
        }

        team.setName(request.name());
        team.setShortName(request.shortName());
        team.setCountry(request.country());

        return TeamMapper.toResponse(teamRepository.save(team));
    }

    // DELETE TEAM
    @Transactional
    public void deleteTeam(Long id) {

        Team team = teamRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found with id: " + id
                        )
                );

        teamRepository.delete(team);
    }
}

