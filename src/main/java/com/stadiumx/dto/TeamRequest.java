package com.stadiumx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TeamRequest(

        @NotBlank(message = "Team name is required")
        @Size(max = 100, message = "Team name cannot exceed 100 characters")
        String name,

        @NotBlank(message = "Short name is required")
        @Size(max = 10, message = "Short name cannot exceed 10 characters")
        String shortName,

        @NotBlank(message = "Country is required")
        @Size(max = 100, message = "Country cannot exceed 100 characters")
        String country

) {
}
