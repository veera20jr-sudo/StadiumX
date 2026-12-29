package com.stadiumx.repository;

import com.stadiumx.entity.Stadium;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StadiumRepository
        extends JpaRepository<Stadium, Long> {

    List<Stadium> findByCityIgnoreCase(String city);

    List<Stadium> findByCountryIgnoreCase(String country);

    List<Stadium> findByCapacityGreaterThan(int capacity);

    List<Stadium> findByNameContainingIgnoreCase(String name);

    boolean existsByNameAndCity(String name, String city);

    @Query("""
            SELECT s FROM Stadium s
            WHERE s.capacity >= :minCapacity
            """)
    List<Stadium> findStadiumsByMinimumCapacity(
            @Param("minCapacity") int capacity
    );

    boolean existsByNameIgnoreCaseAndCityIgnoreCaseAndCountryIgnoreCase(
            String name,
            String city,
            String country
    );
}
