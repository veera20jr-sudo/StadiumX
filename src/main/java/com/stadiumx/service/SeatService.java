package com.stadiumx.service;

import com.stadiumx.dto.SeatRequest;
import com.stadiumx.dto.SeatResponse;
import com.stadiumx.entity.Seat;
import com.stadiumx.entity.Section;
import com.stadiumx.mapper.SeatMapper;
import com.stadiumx.repository.SeatRepository;
import com.stadiumx.repository.SectionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final SectionRepository sectionRepository;

    public SeatService(
            SeatRepository seatRepository,
            SectionRepository sectionRepository
    ) {
        this.seatRepository = seatRepository;
        this.sectionRepository = sectionRepository;
    }

    @Transactional
    public SeatResponse createSeat(SeatRequest request) {

        Section section = sectionRepository
                .findById(request.sectionId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Section not found with ID: "
                                        + request.sectionId()
                        )
                );

        String rowLabel = request.rowLabel()
                .trim()
                .toUpperCase(Locale.ROOT);

        boolean exists =
                seatRepository
                        .existsBySection_IdAndRowLabelIgnoreCaseAndSeatNumber(
                                section.getId(),
                                rowLabel,
                                request.seatNumber()
                        );

        if (exists) {
            throw new IllegalArgumentException(
                    "Seat already exists: Row "
                            + rowLabel
                            + ", Seat "
                            + request.seatNumber()
            );
        }

        Seat seat = new Seat(
                section,
                rowLabel,
                request.seatNumber()
        );

        Seat savedSeat = seatRepository.save(seat);

        return SeatMapper.toResponse(savedSeat);
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsBySection(Long sectionId) {

        if (!sectionRepository.existsById(sectionId)) {
            throw new IllegalArgumentException(
                    "Section not found with ID: " + sectionId
            );
        }

        return seatRepository.findBySection_Id(sectionId)
                .stream()
                .map(SeatMapper::toResponse)
                .toList();
    }
}
