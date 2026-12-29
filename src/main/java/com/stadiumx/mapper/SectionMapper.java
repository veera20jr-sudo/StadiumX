package com.stadiumx.mapper;

import com.stadiumx.dto.SectionResponse;
import com.stadiumx.entity.Section;

public final class SectionMapper {

    private SectionMapper() {
    }

    public static SectionResponse toResponse(Section section) {

        return new SectionResponse(
                section.getId(),
                section.getStadium().getId(),
                section.getStadium().getName(),
                section.getName()
        );
    }
}
