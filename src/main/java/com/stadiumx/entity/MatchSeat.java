package com.stadiumx.entity;

import com.stadiumx.enums.SeatStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "match_seats",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_match_seat",
                        columnNames = {"match_id", "seat_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class MatchSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SeatStatus status = SeatStatus.AVAILABLE;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    public MatchSeat(Match match, Seat seat, BigDecimal price) {
        this.match = match;
        this.seat = seat;
        this.price = price;
        //this.status = SeatStatus.AVAILABLE;
    }
}