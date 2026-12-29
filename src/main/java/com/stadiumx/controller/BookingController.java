package com.stadiumx.controller;

import com.stadiumx.dto.BookingResponse;
import com.stadiumx.dto.CreateBookingRequest;
import com.stadiumx.service.BookingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long bookingId,
            Authentication authentication
    ) {

        bookingService.cancelBooking(
                bookingId,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            Authentication authentication
    ) {

        List<BookingResponse> bookings =
                bookingService.getMyBookings(
                        authentication.getName()
                );

        return ResponseEntity.ok(bookings);
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            Authentication authentication
    ) {

        String customerEmail = authentication.getName();

        BookingResponse response = bookingService.createBooking(
                request,
                customerEmail
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
