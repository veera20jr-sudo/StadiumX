package com.stadiumx.dto;

public record AuthResponse(
        String token,
        String tokenType
) {
}
