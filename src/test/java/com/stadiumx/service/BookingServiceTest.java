package com.stadiumx.service;

import com.stadiumx.dto.CreateBookingRequest;
import com.stadiumx.entity.Match;
import com.stadiumx.entity.MatchSeat;
import com.stadiumx.entity.User;
import com.stadiumx.enums.SeatStatus;

import com.stadiumx.dto.BookingResponse;
import com.stadiumx.entity.Booking;
import com.stadiumx.entity.Seat;
import com.stadiumx.enums.BookingStatus;

import java.math.BigDecimal;

import org.mockito.ArgumentCaptor;

import com.stadiumx.repository.BookingRepository;
import com.stadiumx.repository.MatchRepository;
import com.stadiumx.repository.MatchSeatRepository;
import com.stadiumx.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private MatchSeatRepository matchSeatRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BookingService bookingService;


    // TEST 1: Duplicate seat IDs
    @Test
    void shouldRejectDuplicateSeatIds() {

        // ARRANGE
        String customerEmail = "rahul@example.com";

        CreateBookingRequest request =
                new CreateBookingRequest(
                        1L,
                        List.of(5L, 5L)
                );

        User user = new User();
        Match match = new Match();

        when(userRepository.findByEmail(customerEmail))
                .thenReturn(Optional.of(user));

        when(matchRepository.findById(1L))
                .thenReturn(Optional.of(match));

        // ACT + ASSERT
        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        request,
                        customerEmail
                )
        );

        // VERIFY
        verifyNoInteractions(matchSeatRepository);

        verify(bookingRepository, never()).save(any());
    }


    // TEST 2: Already reserved seat
    @Test
    void shouldRejectAlreadyReservedSeat() {

        // ARRANGE
        String customerEmail = "rahul@example.com";

        CreateBookingRequest request =
                new CreateBookingRequest(
                        1L,
                        List.of(5L)
                );

        User user = new User();
        Match match = mock(Match.class);

        when(match.getId()).thenReturn(1L);

        MatchSeat matchSeat = new MatchSeat();
        matchSeat.setStatus(SeatStatus.RESERVED);
        matchSeat.setMatch(match);

        when(userRepository.findByEmail(customerEmail))
                .thenReturn(Optional.of(user));

        when(matchRepository.findById(1L))
                .thenReturn(Optional.of(match));

        when(matchSeatRepository.findByIdForUpdate(5L))
                .thenReturn(Optional.of(matchSeat));

        // ACT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        request,
                        customerEmail
                )
        );

        // ASSERT
        assertEquals(
                "Seat is already reserved or booked: 5",
                exception.getMessage()
        );

        assertEquals(
                SeatStatus.RESERVED,
                matchSeat.getStatus()
        );

        verify(bookingRepository, never()).save(any());

    }

        @Test
        void shouldRejectSeatBelongingToAnotherMatch() {

            // ARRANGE
            String customerEmail = "rahul@example.com";

            CreateBookingRequest request =
                    new CreateBookingRequest(
                            1L,
                            List.of(10L)
                    );

            User user = new User();

            // The match the customer wants to book
            Match requestedMatch = mock(Match.class);
            when(requestedMatch.getId()).thenReturn(1L);

            // The match the selected seat actually belongs to
            Match seatMatch = mock(Match.class);
            when(seatMatch.getId()).thenReturn(2L);

            MatchSeat matchSeat = new MatchSeat();
            matchSeat.setMatch(seatMatch);
            matchSeat.setStatus(SeatStatus.AVAILABLE);

            when(userRepository.findByEmail(customerEmail))
                    .thenReturn(Optional.of(user));

            when(matchRepository.findById(1L))
                    .thenReturn(Optional.of(requestedMatch));

            when(matchSeatRepository.findByIdForUpdate(10L))
                    .thenReturn(Optional.of(matchSeat));

            // ACT
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> bookingService.createBooking(
                            request,
                            customerEmail
                    )
            );

            // ASSERT
            assertEquals(
                    "Seat does not belong to the selected match",
                    exception.getMessage()
            );

            // Seat must remain available
            assertEquals(
                    SeatStatus.AVAILABLE,
                    matchSeat.getStatus()
            );

            // No booking should be saved
            verify(bookingRepository, never()).save(any());
        }

    @Test
    void shouldCreateBookingSuccessfully() {

        // ARRANGE: Prepare customer and match

        String customerEmail = "rahul@example.com";

        CreateBookingRequest request =
                new CreateBookingRequest(
                        1L,
                        List.of(5L, 6L)
                );

        User user = new User();

        Match match = mock(Match.class);
        when(match.getId()).thenReturn(1L);

        // ARRANGE: Prepare physical seats

        Seat seat1 = mock(Seat.class);
        when(seat1.getId()).thenReturn(101L);

        Seat seat2 = mock(Seat.class);
        when(seat2.getId()).thenReturn(102L);

        // ARRANGE: Prepare match-specific seats

        MatchSeat matchSeat1 = mock(MatchSeat.class);
        MatchSeat matchSeat2 = mock(MatchSeat.class);

        when(matchSeat1.getId()).thenReturn(5L);
        when(matchSeat1.getMatch()).thenReturn(match);
        when(matchSeat1.getStatus()).thenReturn(SeatStatus.AVAILABLE);
        when(matchSeat1.getPrice())
                .thenReturn(new BigDecimal("1000.00"));
        when(matchSeat1.getSeat()).thenReturn(seat1);

        when(matchSeat2.getId()).thenReturn(6L);
        when(matchSeat2.getMatch()).thenReturn(match);
        when(matchSeat2.getStatus()).thenReturn(SeatStatus.AVAILABLE);
        when(matchSeat2.getPrice())
                .thenReturn(new BigDecimal("1500.00"));
        when(matchSeat2.getSeat()).thenReturn(seat2);

        // ARRANGE: Configure repository mocks

        when(userRepository.findByEmail(customerEmail))
                .thenReturn(Optional.of(user));

        when(matchRepository.findById(1L))
                .thenReturn(Optional.of(match));

        when(matchSeatRepository.findByIdForUpdate(5L))
                .thenReturn(Optional.of(matchSeat1));

        when(matchSeatRepository.findByIdForUpdate(6L))
                .thenReturn(Optional.of(matchSeat2));

        // Simulate JPA returning the saved booking
        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Execute the real service method

        BookingResponse response =
                bookingService.createBooking(request, customerEmail);

        // ASSERT: Verify seat reservation

        verify(matchSeat1).setStatus(SeatStatus.RESERVED);
        verify(matchSeat2).setStatus(SeatStatus.RESERVED);

        // ASSERT: Verify booking details

        ArgumentCaptor<Booking> bookingCaptor =
                ArgumentCaptor.forClass(Booking.class);

        verify(bookingRepository).save(bookingCaptor.capture());

        Booking savedBooking = bookingCaptor.getValue();

        assertEquals(
                BookingStatus.PENDING_PAYMENT,
                savedBooking.getStatus()
        );

        assertEquals(
                new BigDecimal("2500.00"),
                savedBooking.getTotalAmount()
        );

        assertEquals(2, savedBooking.getItems().size());

        // ASSERT: Verify response

        assertEquals(1L, response.matchId());

        assertEquals(
                BookingStatus.PENDING_PAYMENT,
                response.status()
        );

        assertEquals(
                new BigDecimal("2500.00"),
                response.totalAmount()
        );

        assertEquals(2, response.items().size());
    }
    }
