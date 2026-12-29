package com.stadiumx.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "stadiums",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_stadium_name_city_country",
                        columnNames = {"name", "city", "country"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_stadium_city",
                        columnList = "city"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Stadium {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(lombok.AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(nullable = false)
    private int capacity;

    public Stadium(String name, String city,
                   String country, int capacity) {

        this.name = name;
        this.city = city;
        this.country = country;
        this.capacity = capacity;
    }
}