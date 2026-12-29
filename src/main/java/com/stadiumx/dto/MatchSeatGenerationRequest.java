package com.stadiumx.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MatchSeatGenerationRequest(

        @NotNull(message = "Ticket price is required")
        @DecimalMin(
                value = "0.01",
                message = "Ticket price must be greater than zero"
        )
        @Digits(
                integer = 8,
                fraction = 2,
                message = "Ticket price must have at most 8 integer digits and 2 decimal places"
        )
        BigDecimal price

) {
}
