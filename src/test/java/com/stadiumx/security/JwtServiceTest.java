package com.stadiumx.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {

        String secret = Base64.getEncoder()
                .encodeToString(
                        "StadiumXJwtSecretKeyForTesting123456"
                                .getBytes()
                );

        jwtService = new JwtService(secret, 3600000);

        userDetails = User.withUsername("customer@example.com")
                .password("password")
                .roles("CUSTOMER")
                .build();
    }

    @Test
    void shouldGenerateToken() {

        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldExtractCorrectUsername() {

        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertEquals("customer@example.com", username);
    }

    @Test
    void shouldValidateCorrectToken() {

        String token = jwtService.generateToken(userDetails);

        boolean result = jwtService.isTokenValid(token, userDetails);

        assertTrue(result);
    }

    @Test
    void shouldRejectTokenForDifferentUser() {

        String token = jwtService.generateToken(userDetails);

        UserDetails differentUser = User.withUsername("admin@example.com")
                .password("password")
                .roles("ADMIN")
                .build();

        boolean result = jwtService.isTokenValid(token, differentUser);

        assertFalse(result);
    }

    @Test
    void shouldRejectExpiredToken() {

        JwtService expiredJwtService = new JwtService(
                Base64.getEncoder()
                        .encodeToString(
                                "StadiumXJwtSecretKeyForTesting123456"
                                        .getBytes()
                        ),
                -1000
        );

        String expiredToken =
                expiredJwtService.generateToken(userDetails);

        boolean result =
                jwtService.isTokenValid(expiredToken, userDetails);

        assertFalse(result);
    }
}