package com.stadiumx.controller;

import com.stadiumx.dto.SeatRequest;
import com.stadiumx.dto.SeatResponse;
import com.stadiumx.service.SeatService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
@Validated
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping
    public ResponseEntity<SeatResponse> createSeat(
            @Valid @RequestBody SeatRequest request
    ) {

        SeatResponse response =
                seatService.createSeat(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/section/{sectionId}")
    public ResponseEntity<List<SeatResponse>> getSeatsBySection(
            @PathVariable
            @Positive
            Long sectionId
    ) {

        List<SeatResponse> seats =
                seatService.getSeatsBySection(sectionId);

        return ResponseEntity.ok(seats);
    }
}
