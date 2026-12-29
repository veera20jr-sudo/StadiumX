package com.stadiumx.dto;

public record SeatResponse(

        Long id,

        Long sectionId,

        String sectionName,

        String rowLabel,

        Integer seatNumber

) {
}
