package com.stadiumx.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldReturn404ForResourceNotFound() {

        ResourceNotFoundException exception =
                new ResourceNotFoundException(
                        "Booking not found: 10"
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleNotFound(exception);

        assertEquals(404, response.getStatusCode().value());

        assertNotNull(response.getBody());

        assertEquals(
                "Booking not found: 10",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturn400ForIllegalArgument() {

        IllegalArgumentException exception =
                new IllegalArgumentException(
                        "Booking reservation has expired"
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleIllegalArgument(exception);

        assertEquals(400, response.getStatusCode().value());

        assertNotNull(response.getBody());

        assertEquals(
                "Booking reservation has expired",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturn409ForIllegalState() {

        IllegalStateException exception =
                new IllegalStateException(
                        "Booking contains a seat that is not reserved"
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleIllegalState(exception);

        assertEquals(409, response.getStatusCode().value());

        assertNotNull(response.getBody());

        assertEquals(
                "Booking contains a seat that is not reserved",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturn403ForAccessDenied() {

        org.springframework.security.access.AccessDeniedException exception =
                new org.springframework.security.access.AccessDeniedException(
                        "You cannot pay for another customer's booking"
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleAccessDenied(exception);

        assertEquals(403, response.getStatusCode().value());

        assertNotNull(response.getBody());

        assertEquals(
                "You cannot pay for another customer's booking",
                response.getBody().get("message")
        );
    }
}