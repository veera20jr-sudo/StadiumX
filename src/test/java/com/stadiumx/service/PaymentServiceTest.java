package com.stadiumx.service;

import com.stadiumx.dto.PaymentRequest;
import com.stadiumx.dto.PaymentResponse;
import com.stadiumx.entity.*;
import com.stadiumx.enums.*;

import org.springframework.security.access.AccessDeniedException;

import com.stadiumx.repository.BookingRepository;
import com.stadiumx.repository.PaymentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void shouldProcessPaymentSuccessfully() {

        // ARRANGE: Prepare booking owner
        User user = mock(User.class);
        when(user.getEmail()).thenReturn("rahul@example.com");

        // ARRANGE: Prepare reserved seat
        MatchSeat matchSeat = new MatchSeat();
        matchSeat.setStatus(SeatStatus.RESERVED);

        BookingItem bookingItem = mock(BookingItem.class);
        when(bookingItem.getMatchSeat()).thenReturn(matchSeat);

        // ARRANGE: Prepare booking
        Booking booking = mock(Booking.class);

        when(booking.getUser()).thenReturn(user);
        when(booking.getStatus())
                .thenReturn(BookingStatus.PENDING_PAYMENT);
        when(booking.getExpiresAt())
                .thenReturn(LocalDateTime.now().plusMinutes(10));
        when(booking.getItems())
                .thenReturn(List.of(bookingItem));
        when(booking.getTotalAmount())
                .thenReturn(new BigDecimal("1500.00"));

        // Return CONFIRMED after the service updates the booking
        when(booking.getStatus()).thenReturn(
                BookingStatus.PENDING_PAYMENT,
                BookingStatus.CONFIRMED
        );

        when(booking.getId()).thenReturn(10L);

        // ARRANGE: Mock repository
        when(bookingRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(booking));

        // Prepare payment request
        PaymentRequest request = mock(PaymentRequest.class);

        // Return a mock payment from repository
        Payment savedPayment = mock(Payment.class);

        when(savedPayment.getId()).thenReturn(100L);
        when(savedPayment.getAmount())
                .thenReturn(new BigDecimal("1500.00"));
        when(savedPayment.getStatus())
                .thenReturn(PaymentStatus.SUCCESS);

        when(paymentRepository.save(any(Payment.class)))
                .thenReturn(savedPayment);

        // ACT
        PaymentResponse response =
                paymentService.processPayment(
                        10L,
                        request,
                        "rahul@example.com"
                );

        // ASSERT: Verify booking confirmation
        verify(booking).setStatus(BookingStatus.CONFIRMED);

        // ASSERT: Verify seat status
        assertEquals(SeatStatus.BOOKED, matchSeat.getStatus());

        // ASSERT: Verify payment response
        assertEquals(100L, response.paymentId());
        assertEquals(10L, response.bookingId());

        assertEquals(
                PaymentStatus.SUCCESS,
                response.paymentStatus()
        );

        assertEquals(
                BookingStatus.CONFIRMED,
                response.bookingStatus()
        );

        // ASSERT: Payment was saved exactly once
        verify(paymentRepository, times(1))
                .save(any(Payment.class));
    }

    @Test
    void shouldRejectPaymentForAlreadyConfirmedBooking() {

        // ARRANGE: Prepare the booking owner
        String customerEmail = "rahul@example.com";

        User user = mock(User.class);
        when(user.getEmail()).thenReturn(customerEmail);

        // ARRANGE: Prepare an already confirmed booking
        Booking booking = mock(Booking.class);

        when(booking.getUser()).thenReturn(user);

        when(booking.getStatus())
                .thenReturn(BookingStatus.CONFIRMED);

        // ARRANGE: Mock repository response
        when(bookingRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(booking));

        PaymentRequest request = mock(PaymentRequest.class);

        // ACT: Attempt to pay again
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(
                        10L,
                        request,
                        customerEmail
                )
        );

        // ASSERT: Verify the expected error
        assertEquals(
                "Booking is not awaiting payment",
                exception.getMessage()
        );

        // ASSERT: Payment must not be saved
        verify(paymentRepository, never())
                .save(any(Payment.class));

        // ASSERT: Booking must not be modified
        verify(booking, never())
                .setStatus(any(BookingStatus.class));
    }

    @Test
    void shouldRejectPaymentForExpiredBooking() {

        // ARRANGE: Prepare customer
        String customerEmail = "rahul@example.com";

        User user = mock(User.class);
        when(user.getEmail()).thenReturn(customerEmail);

        // ARRANGE: Prepare expired booking
        Booking booking = mock(Booking.class);

        when(booking.getUser()).thenReturn(user);

        when(booking.getStatus())
                .thenReturn(BookingStatus.PENDING_PAYMENT);

        // Reservation expired 5 minutes ago
        when(booking.getExpiresAt())
                .thenReturn(LocalDateTime.now().minusMinutes(5));

        // ARRANGE: Repository returns the expired booking
        when(bookingRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(booking));

        PaymentRequest request = mock(PaymentRequest.class);

        // ACT: Attempt payment
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(
                        10L,
                        request,
                        customerEmail
                )
        );

        // ASSERT: Verify correct error
        assertEquals(
                "Booking reservation has expired",
                exception.getMessage()
        );

        // ASSERT: No payment should be created
        verify(paymentRepository, never())
                .save(any(Payment.class));

        // ASSERT: Booking must not be confirmed
        verify(booking, never())
                .setStatus(BookingStatus.CONFIRMED);
    }

    @Test
    void shouldRejectPaymentFromAnotherCustomer() {

        // ARRANGE: Rahul owns the booking
        String bookingOwnerEmail = "rahul@example.com";

        // Rohit is attempting the payment
        String requestingCustomerEmail = "rohit@example.com";

        User bookingOwner = mock(User.class);

        when(bookingOwner.getEmail())
                .thenReturn(bookingOwnerEmail);

        Booking booking = mock(Booking.class);

        when(booking.getUser())
                .thenReturn(bookingOwner);

        // Repository returns Rahul's booking
        when(bookingRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(booking));

        PaymentRequest request = mock(PaymentRequest.class);

        // ACT: Rohit attempts to pay
        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> paymentService.processPayment(
                        10L,
                        request,
                        requestingCustomerEmail
                )
        );

        // ASSERT: Verify the correct error
        assertEquals(
                "You cannot pay for another customer's booking",
                exception.getMessage()
        );

        // ASSERT: No payment should be saved
        verify(paymentRepository, never())
                .save(any(Payment.class));

        // ASSERT: Booking must not be modified
        verify(booking, never())
                .setStatus(BookingStatus.CONFIRMED);
    }

    @Test
    void shouldRejectPaymentWhenSeatIsNotReserved() {

        // ARRANGE: Customer
        String customerEmail = "rahul@example.com";

        User user = mock(User.class);

        when(user.getEmail())
                .thenReturn(customerEmail);

        // ARRANGE: Seat is AVAILABLE instead of RESERVED
        MatchSeat matchSeat = new MatchSeat();
        matchSeat.setStatus(SeatStatus.AVAILABLE);

        BookingItem bookingItem = mock(BookingItem.class);

        when(bookingItem.getMatchSeat())
                .thenReturn(matchSeat);

        // ARRANGE: Booking
        Booking booking = mock(Booking.class);

        when(booking.getUser())
                .thenReturn(user);

        when(booking.getStatus())
                .thenReturn(BookingStatus.PENDING_PAYMENT);

        when(booking.getExpiresAt())
                .thenReturn(LocalDateTime.now().plusMinutes(10));

        when(booking.getItems())
                .thenReturn(List.of(bookingItem));

        // ARRANGE: Repository
        when(bookingRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(booking));

        PaymentRequest request = mock(PaymentRequest.class);

        // ACT: Attempt payment
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> paymentService.processPayment(
                        10L,
                        request,
                        customerEmail
                )
        );

        // ASSERT: Correct exception message
        assertEquals(
                "Booking contains a seat that is not reserved",
                exception.getMessage()
        );

        // ASSERT: No payment should be saved
        verify(paymentRepository, never())
                .save(any(Payment.class));

        // ASSERT: Booking must not be confirmed
        verify(booking, never())
                .setStatus(BookingStatus.CONFIRMED);

        // ASSERT: Seat must remain AVAILABLE
        assertEquals(
                SeatStatus.AVAILABLE,
                matchSeat.getStatus()
        );
    }
}