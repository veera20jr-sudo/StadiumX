package com.stadiumx.dto;

import com.stadiumx.enums.Role;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role
) {
}
