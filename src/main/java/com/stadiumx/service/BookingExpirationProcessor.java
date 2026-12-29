package com.stadiumx.service;

import com.stadiumx.entity.Booking;
import com.stadiumx.entity.BookingItem;
import com.stadiumx.entity.MatchSeat;
import com.stadiumx.enums.BookingStatus;
import com.stadiumx.enums.SeatStatus;
import com.stadiumx.repository.BookingRepository;
import com.stadiumx.repository.MatchSeatRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class BookingExpirationProcessor {

    private final BookingRepository bookingRepository;
    private final MatchSeatRepository matchSeatRepository;

    public BookingExpirationProcessor(
            BookingRepository bookingRepository,
            MatchSeatRepository matchSeatRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.matchSeatRepository = matchSeatRepository;
    }

    @Transactional
    public void expireSingleBooking(Long bookingId) {

        // 1. Lock the booking
        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow();

        // 2. Check whether it still needs expiration
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            return;
        }

        // 3. Check expiration time again
        if (booking.getExpiresAt().isAfter(LocalDateTime.now())) {
            return;
        }

        // 4. Sort seats for consistent locking order
        List<Long> matchSeatIds = booking.getItems()
                .stream()
                .map(item -> item.getMatchSeat().getId())
                .sorted()
                .toList();

        // 5. Lock and release each reserved seat
        for (Long matchSeatId : matchSeatIds) {

            MatchSeat matchSeat = matchSeatRepository
                    .findByIdForUpdate(matchSeatId)
                    .orElseThrow();

            if (matchSeat.getStatus() != SeatStatus.RESERVED) {
                throw new IllegalStateException(
                        "Expected RESERVED seat: " + matchSeatId
                );
            }

            matchSeat.setStatus(SeatStatus.AVAILABLE);
        }

        // 6. Expire booking
        booking.setStatus(BookingStatus.EXPIRED);
    }
}