package com.stadiumx.controller;

import com.stadiumx.dto.PaymentRequest;
import com.stadiumx.dto.PaymentResponse;
import com.stadiumx.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{bookingId}/payments")
    public ResponseEntity<PaymentResponse> processPayment(
            @PathVariable Long bookingId,
            @Valid @RequestBody PaymentRequest request,
            Authentication authentication
    ) {

        String customerEmail = authentication.getName();

        PaymentResponse response = paymentService.processPayment(
                bookingId,
                request,
                customerEmail
        );

        return ResponseEntity.ok(response);
    }
}

