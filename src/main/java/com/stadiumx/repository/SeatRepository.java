package com.stadiumx.repository;

import com.stadiumx.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findBySection_Id(Long sectionId);

    List<Seat> findBySection_Stadium_Id(Long stadiumId);

    boolean existsBySection_IdAndRowLabelIgnoreCaseAndSeatNumber(
            Long sectionId,
            String rowLabel,
            Integer seatNumber
    );
}