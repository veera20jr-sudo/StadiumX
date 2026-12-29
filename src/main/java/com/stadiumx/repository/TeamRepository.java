package com.stadiumx.repository;

import com.stadiumx.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamRepository
        extends JpaRepository<Team, Long> {

    List<Team> findByCountryIgnoreCase(String country);

    List<Team> findByNameContainingIgnoreCase(String name);

    //boolean existsByNameAndCountry(String name, String country);

    boolean existsByNameIgnoreCaseAndCountryIgnoreCase(
            String name,
            String country
    );
}