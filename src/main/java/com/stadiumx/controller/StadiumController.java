package com.stadiumx.controller;

import com.stadiumx.dto.StadiumRequest;
import com.stadiumx.dto.StadiumResponse;
import com.stadiumx.service.StadiumService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stadiums")
public class StadiumController {

    private final StadiumService stadiumService;

    public StadiumController(StadiumService stadiumService) {
        this.stadiumService = stadiumService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<StadiumResponse> createStadium(
            @Valid @RequestBody StadiumRequest request) {

        StadiumResponse response =
                stadiumService.createStadium(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL / FILTER BY CITY
    @GetMapping
    public ResponseEntity<List<StadiumResponse>> getStadiums(
            @RequestParam(required = false) String city) {

        if (city != null && !city.isBlank()) {
            return ResponseEntity.ok(
                    stadiumService.getStadiumsByCity(city)
            );
        }

        return ResponseEntity.ok(
                stadiumService.getAllStadiums()
        );
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<StadiumResponse> getStadiumById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                stadiumService.getStadiumById(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<StadiumResponse> updateStadium(
            @PathVariable Long id,
            @Valid @RequestBody StadiumRequest request) {

        return ResponseEntity.ok(
                stadiumService.updateStadium(id, request)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStadium(
            @PathVariable Long id) {

        stadiumService.deleteStadium(id);

        return ResponseEntity.noContent().build();
    }
}