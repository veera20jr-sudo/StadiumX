package com.stadiumx.service;

import com.stadiumx.dto.PaymentRequest;
import com.stadiumx.dto.PaymentResponse;
import com.stadiumx.entity.Booking;
import com.stadiumx.entity.BookingItem;
import com.stadiumx.entity.MatchSeat;
import com.stadiumx.entity.Payment;
import com.stadiumx.enums.BookingStatus;
import com.stadiumx.enums.PaymentStatus;
import com.stadiumx.enums.SeatStatus;
import com.stadiumx.exception.ResourceNotFoundException;
import com.stadiumx.repository.BookingRepository;
import com.stadiumx.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PaymentService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public PaymentResponse processPayment(
            Long bookingId,
            PaymentRequest request,
            String customerEmail
    ) {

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
            throw new org.springframework.security.access.AccessDeniedException(
                    "You cannot pay for another customer's booking"
            );
        }

        // 3. Verify booking status
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException(
                    "Booking is not awaiting payment"
            );
        }

        // 4. Check reservation expiration
        if (!booking.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Booking reservation has expired"
            );
        }

        // 5. Verify seat reservation status
        for (BookingItem item : booking.getItems()) {

            MatchSeat matchSeat = item.getMatchSeat();

            if (matchSeat.getStatus() != SeatStatus.RESERVED) {
                throw new IllegalStateException(
                        "Booking contains a seat that is not reserved"
                );
            }
        }

        // 6. Simulate a successful payment
        Payment payment = new Payment(
                booking,
                booking.getTotalAmount(),
                request.paymentMethod(),
                PaymentStatus.SUCCESS
        );

        Payment savedPayment = paymentRepository.save(payment);

        // 7. Confirm booking
        booking.setStatus(BookingStatus.CONFIRMED);

        // 8. Mark seats as booked
        for (BookingItem item : booking.getItems()) {
            item.getMatchSeat().setStatus(SeatStatus.BOOKED);
        }

        // 9. Build response
        return new PaymentResponse(
                savedPayment.getId(),
                booking.getId(),
                savedPayment.getAmount(),
                savedPayment.getMethod(),
                savedPayment.getStatus(),
                booking.getStatus(),
                savedPayment.getCreatedAt()
        );
    }
}