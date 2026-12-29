package com.stadiumx.repository;

import com.stadiumx.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SectionRepository extends JpaRepository<Section, Long> {

    List<Section> findByStadium_Id(Long stadiumId);

    boolean existsByStadium_IdAndNameIgnoreCase(
            Long stadiumId,
            String name
    );
}
