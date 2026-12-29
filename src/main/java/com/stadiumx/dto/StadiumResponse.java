package com.stadiumx.dto;

public record StadiumResponse(

        Long id,
        String name,
        String city,
        String country,
        int capacity

) {
}