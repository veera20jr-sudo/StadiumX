package com.stadiumx.security;

import com.stadiumx.config.SecurityConfig;
import com.stadiumx.controller.AdminBookingController;
import com.stadiumx.service.BookingService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AdminBookingController.class)
@Import(SecurityConfig.class)
@EnableWebSecurity
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUpJwtFilter() throws Exception {

        doAnswer(invocation -> {

            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);

            chain.doFilter(request, response);

            return null;

        }).when(jwtAuthenticationFilter)
                .doFilter(
                        any(ServletRequest.class),
                        any(ServletResponse.class),
                        any(FilterChain.class)
                );
    }

    @Test
    void guestCannotAccessAdminBookings() throws Exception {

        mockMvc.perform(get("/api/admin/bookings"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(bookingService);
    }

    @Test
    void customerCannotAccessAdminBookings() throws Exception {

        mockMvc.perform(
                        get("/api/admin/bookings")
                                .with(user("customer@example.com").roles("CUSTOMER"))
                )
                .andExpect(status().isForbidden());

        verifyNoInteractions(bookingService);
    }

    @Test
    void adminCanAccessAdminBookings() throws Exception {

        when(bookingService.getAllBookings())
                .thenReturn(List.of());

        mockMvc.perform(
                        get("/api/admin/bookings")
                                .with(user("admin@example.com").roles("ADMIN"))
                )
                .andExpect(status().isOk());

        verify(bookingService).getAllBookings();
    }
}