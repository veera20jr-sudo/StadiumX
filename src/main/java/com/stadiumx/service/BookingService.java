package com.stadiumx.service;

import com.stadiumx.dto.BookingItemResponse;
import com.stadiumx.dto.BookingResponse;
import com.stadiumx.dto.CreateBookingRequest;
import com.stadiumx.entity.Booking;
import com.stadiumx.entity.BookingItem;
import com.stadiumx.entity.Match;
import com.stadiumx.entity.MatchSeat;
import com.stadiumx.entity.User;
import com.stadiumx.enums.MatchStatus;
import com.stadiumx.enums.SeatStatus;
import com.stadiumx.exception.ResourceNotFoundException;
import com.stadiumx.repository.BookingRepository;
import com.stadiumx.repository.MatchRepository;
import com.stadiumx.repository.MatchSeatRepository;
import com.stadiumx.repository.UserRepository;


import com.stadiumx.enums.BookingStatus;

import org.springframework.security.access.AccessDeniedException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final MatchRepository matchRepository;
    private final MatchSeatRepository matchSeatRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            MatchRepository matchRepository,
            MatchSeatRepository matchSeatRepository,
            UserRepository userRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.matchRepository = matchRepository;
        this.matchSeatRepository = matchSeatRepository;
        this.userRepository = userRepository;
    }

    private BookingResponse mapToBookingResponse(Booking booking) {

        List<BookingItemResponse> items = booking.getItems()
                .stream()
                .map(item -> new BookingItemResponse(
                        item.getMatchSeat().getId(),
                        item.getMatchSeat().getSeat().getId(),
                        item.getPrice()
                ))
                .toList();

        return new BookingResponse(
                booking.getId(),
                booking.getMatch().getId(),
                booking.getStatus(),
                booking.getTotalAmount(),
                booking.getCreatedAt(),
                booking.getExpiresAt(),
                items
        );
    }


    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {

        return bookingRepository.findAll()
                .stream()
                .map(this::mapToBookingResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found: " + bookingId
                        )
                );

        return mapToBookingResponse(booking);
    }

    @Transactional
    public void cancelBooking(Long bookingId, String customerEmail) {

        // 1. Lock the booking
        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found: " + bookingId
                        )
                );

        // 2. Verify booking ownership
        if (!booking.getUser().getEmail().equals(customerEmail)) {
            throw new AccessDeniedException(
                    "You cannot cancel another customer's booking"
            );
        }

        // 3. Verify booking status
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException(
                    "Only pending bookings can be cancelled"
            );
        }

        // 4. Lock associated seats before releasing them
        for (BookingItem item : booking.getItems()) {

            Long matchSeatId = item.getMatchSeat().getId();

            MatchSeat matchSeat = matchSeatRepository
                    .findByIdForUpdate(matchSeatId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Match seat not found: " + matchSeatId
                            )
                    );

            if (matchSeat.getStatus() != SeatStatus.RESERVED) {
                throw new IllegalStateException(
                        "Cannot release a seat that is not reserved"
                );
            }

            matchSeat.setStatus(SeatStatus.AVAILABLE);
        }

        // 5. Cancel booking
        booking.setStatus(BookingStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(String customerEmail) {

        List<Booking> bookings =
                bookingRepository.findByUser_EmailOrderByCreatedAtDesc(
                        customerEmail
                );

        return bookings.stream()
                .map(booking -> {

                    List<BookingItemResponse> items =
                            booking.getItems()
                                    .stream()
                                    .map(item -> new BookingItemResponse(
                                            item.getMatchSeat().getId(),
                                            item.getMatchSeat().getSeat().getId(),
                                            item.getPrice()
                                    ))
                                    .toList();

                    return new BookingResponse(
                            booking.getId(),
                            booking.getMatch().getId(),
                            booking.getStatus(),
                            booking.getTotalAmount(),
                            booking.getCreatedAt(),
                            booking.getExpiresAt(),
                            items
                    );
                })
                .toList();
    }

    @Transactional
    public BookingResponse createBooking(
            CreateBookingRequest request,
            String customerEmail
    ) {

        // 1. Find the authenticated customer
        User user = userRepository.findByEmail(customerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        // 2. Find the match
        Match match = matchRepository.findById(request.matchId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Match not found")
                );

        if (match.getStatus() != MatchStatus.SCHEDULED
                || !match.getMatchDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Bookings are only allowed for future scheduled matches"
            );
        }

        // 3. Reject duplicate seat IDs
        Set<Long> uniqueSeatIds =
                new HashSet<>(request.matchSeatIds());

        if (uniqueSeatIds.size() != request.matchSeatIds().size()) {
            throw new IllegalArgumentException(
                    "Duplicate seat IDs are not allowed"
            );
        }

        // 4. Sort IDs to reduce deadlock risk
        List<Long> sortedSeatIds = new ArrayList<>(uniqueSeatIds);
        sortedSeatIds.sort(Comparator.naturalOrder());

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setMatch(match);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(10));

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 5. Lock and validate every requested seat
        for (Long matchSeatId : sortedSeatIds) {

            MatchSeat matchSeat = matchSeatRepository
                    .findByIdForUpdate(matchSeatId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Match seat not found: " + matchSeatId
                            )
                    );

            if (!matchSeat.getMatch().getId().equals(match.getId())) {
                throw new IllegalArgumentException(
                        "Seat does not belong to the selected match"
                );
            }

            if (matchSeat.getStatus() != SeatStatus.AVAILABLE) {
                throw new IllegalArgumentException(
                        "Seat is already reserved or booked: " + matchSeatId
                );
            }

            // 6. Reserve seat
            matchSeat.setStatus(SeatStatus.RESERVED);

            // 7. Store the original price in the booking item
            BookingItem item = new BookingItem(
                    matchSeat,
                    matchSeat.getPrice()
            );

            booking.addItem(item);

            // 8. Calculate total
            totalAmount = totalAmount.add(matchSeat.getPrice());
        }

        booking.setTotalAmount(totalAmount);

        // 9. Save booking and booking items
        Booking savedBooking = bookingRepository.save(booking);

        // 10. Build response
        List<BookingItemResponse> itemResponses =
                savedBooking.getItems()
                        .stream()
                        .map(item -> new BookingItemResponse(
                                item.getMatchSeat().getId(),
                                item.getMatchSeat().getSeat().getId(),
                                item.getPrice()
                        ))
                        .toList();

        return new BookingResponse(
                savedBooking.getId(),
                savedBooking.getMatch().getId(),
                savedBooking.getStatus(),
                savedBooking.getTotalAmount(),
                savedBooking.getCreatedAt(),
                savedBooking.getExpiresAt(),
                itemResponses
        );
    }
}
