package com.stadiumx.mapper;

import com.stadiumx.dto.StadiumRequest;
import com.stadiumx.dto.StadiumResponse;
import com.stadiumx.entity.Stadium;

public class StadiumMapper {

    public static Stadium toEntity(StadiumRequest request) {

        return new Stadium(
                request.name(),
                request.city(),
                request.country(),
                request.capacity()
        );
    }

    public static StadiumResponse toResponse(Stadium stadium) {

        return new StadiumResponse(
                stadium.getId(),
                stadium.getName(),
                stadium.getCity(),
                stadium.getCountry(),
                stadium.getCapacity()
        );
    }
}
