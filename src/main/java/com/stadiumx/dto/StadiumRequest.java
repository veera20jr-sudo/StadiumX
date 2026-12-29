package com.stadiumx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StadiumRequest(

        @NotBlank(message = "Stadium name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "City is required")
        @Size(max = 100)
        String city,

        @NotBlank(message = "Country is required")
        @Size(max = 100)
        String country,

        @Positive(message = "Capacity must be greater than zero")
        int capacity

) {
}
