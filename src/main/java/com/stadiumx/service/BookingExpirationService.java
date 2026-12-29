package com.stadiumx.service;

import com.stadiumx.entity.Booking;
import com.stadiumx.enums.BookingStatus;
import com.stadiumx.repository.BookingRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingExpirationService {

    private final BookingRepository bookingRepository;
    private final BookingExpirationProcessor expirationProcessor;

    public BookingExpirationService(
            BookingRepository bookingRepository,
            BookingExpirationProcessor expirationProcessor
    ) {
        this.bookingRepository = bookingRepository;
        this.expirationProcessor = expirationProcessor;
    }

    @Scheduled(fixedDelay = 60000)
    public void expireBookings() {

        List<Booking> expiredBookings =
                bookingRepository.findByStatusAndExpiresAtBefore(
                        BookingStatus.PENDING_PAYMENT,
                        LocalDateTime.now()
                );

        for (Booking booking : expiredBookings) {
            try {
                expirationProcessor.expireSingleBooking(booking.getId());
            } catch (Exception e) {
                System.err.println(
                        "Failed to expire booking " +
                                booking.getId() + ": " + e.getMessage()
                );
            }
        }
    }
}
