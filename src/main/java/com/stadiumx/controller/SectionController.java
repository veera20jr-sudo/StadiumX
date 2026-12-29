package com.stadiumx.controller;

import com.stadiumx.dto.SectionRequest;
import com.stadiumx.dto.SectionResponse;
import com.stadiumx.service.SectionService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sections")
@Validated
public class SectionController {

    private final SectionService sectionService;

    public SectionController(SectionService sectionService) {
        this.sectionService = sectionService;
    }

    @PostMapping
    public ResponseEntity<SectionResponse> createSection(
            @Valid @RequestBody SectionRequest request
    ) {

        SectionResponse response =
                sectionService.createSection(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/stadium/{stadiumId}")
    public ResponseEntity<List<SectionResponse>> getSectionsByStadium(
            @PathVariable
            @Positive
            Long stadiumId
    ) {

        List<SectionResponse> sections =
                sectionService.getSectionsByStadium(stadiumId);

        return ResponseEntity.ok(sections);
    }
}