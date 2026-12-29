package com.stadiumx.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "booking_items")
@Getter
@Setter
@NoArgsConstructor
public class BookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_seat_id", nullable = false)
    private MatchSeat matchSeat;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    public BookingItem(MatchSeat matchSeat, BigDecimal price) {
        this.matchSeat = matchSeat;
        this.price = price;
    }
}