package com.stadiumx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SectionRequest(

        @NotNull(message = "Stadium ID is required")
        @Positive(message = "Stadium ID must be positive")
        Long stadiumId,

        @NotBlank(message = "Section name is required")
        @Size(max = 100, message = "Section name cannot exceed 100 characters")
        String name

) {
}
