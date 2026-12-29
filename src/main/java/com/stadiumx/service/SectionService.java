package com.stadiumx.service;

import com.stadiumx.dto.SectionRequest;
import com.stadiumx.dto.SectionResponse;
import com.stadiumx.entity.Section;
import com.stadiumx.entity.Stadium;
import com.stadiumx.mapper.SectionMapper;
import com.stadiumx.repository.SectionRepository;
import com.stadiumx.repository.StadiumRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SectionService {

    private final SectionRepository sectionRepository;
    private final StadiumRepository stadiumRepository;

    public SectionService(
            SectionRepository sectionRepository,
            StadiumRepository stadiumRepository
    ) {
        this.sectionRepository = sectionRepository;
        this.stadiumRepository = stadiumRepository;
    }

    @Transactional
    public SectionResponse createSection(SectionRequest request) {

        Stadium stadium = stadiumRepository
                .findById(request.stadiumId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Stadium not found with ID: "
                                        + request.stadiumId()
                        )
                );

        String sectionName = request.name().trim();

        boolean exists =
                sectionRepository.existsByStadium_IdAndNameIgnoreCase(
                        stadium.getId(),
                        sectionName
                );

        if (exists) {
            throw new IllegalArgumentException(
                    "Section already exists in this stadium: "
                            + sectionName
            );
        }

        Section section = new Section(
                stadium,
                sectionName
        );

        Section savedSection = sectionRepository.save(section);

        return SectionMapper.toResponse(savedSection);
    }

    @Transactional(readOnly = true)
    public List<SectionResponse> getSectionsByStadium(Long stadiumId) {

        if (!stadiumRepository.existsById(stadiumId)) {
            throw new IllegalArgumentException(
                    "Stadium not found with ID: " + stadiumId
            );
        }

        return sectionRepository.findByStadium_Id(stadiumId)
                .stream()
                .map(SectionMapper::toResponse)
                .toList();
    }
}
