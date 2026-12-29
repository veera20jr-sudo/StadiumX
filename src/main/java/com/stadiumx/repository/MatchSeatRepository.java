package com.stadiumx.repository;

import com.stadiumx.entity.MatchSeat;
import com.stadiumx.enums.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import java.util.List;

public interface MatchSeatRepository extends JpaRepository<MatchSeat, Long> {

    List<MatchSeat> findByMatch_Id(Long matchId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ms
        FROM MatchSeat ms
        WHERE ms.id = :matchSeatId
        """)
    Optional<MatchSeat> findByIdForUpdate(
            @Param("matchSeatId") Long matchSeatId
    );

    List<MatchSeat> findByMatch_IdAndStatus(
            Long matchId,
            SeatStatus status
    );

    boolean existsByMatch_IdAndSeat_Id(
            Long matchId,
            Long seatId
    );

    long countByMatch_IdAndStatus(
            Long matchId,
            SeatStatus status
    );
}
