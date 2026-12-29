package com.stadiumx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SeatRequest(

        @NotNull(message = "Section ID is required")
        @Positive(message = "Section ID must be positive")
        Long sectionId,

        @NotBlank(message = "Row label is required")
        @Size(max = 10, message = "Row label cannot exceed 10 characters")
        String rowLabel,

        @NotNull(message = "Seat number is required")
        @Positive(message = "Seat number must be greater than zero")
        Integer seatNumber

) {
}
