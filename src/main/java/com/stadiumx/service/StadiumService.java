package com.stadiumx.service;

import com.stadiumx.dto.StadiumRequest;
import com.stadiumx.dto.StadiumResponse;
import com.stadiumx.entity.Stadium;
import com.stadiumx.exception.DuplicateResourceException;
import com.stadiumx.exception.ResourceNotFoundException;
import com.stadiumx.mapper.StadiumMapper;
import com.stadiumx.repository.StadiumRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StadiumService {

    private final StadiumRepository stadiumRepository;

    public StadiumService(StadiumRepository stadiumRepository) {
        this.stadiumRepository = stadiumRepository;
    }

    // CREATE
    @Transactional
    public StadiumResponse createStadium(StadiumRequest request) {

        boolean exists = stadiumRepository
                .existsByNameIgnoreCaseAndCityIgnoreCaseAndCountryIgnoreCase(
                        request.name(),
                        request.city(),
                        request.country()
                );

        if (exists) {
            throw new DuplicateResourceException(
                    "Stadium already exists"
            );
        }

        Stadium stadium = StadiumMapper.toEntity(request);

        Stadium savedStadium = stadiumRepository.save(stadium);

        return StadiumMapper.toResponse(savedStadium);
    }

    // GET ALL
    @Transactional(readOnly = true)
    public List<StadiumResponse> getAllStadiums() {

        return stadiumRepository.findAll()
                .stream()
                .map(StadiumMapper::toResponse)
                .toList();
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public StadiumResponse getStadiumById(Long id) {

        Stadium stadium = stadiumRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Stadium with ID " + id + " not found"
                        )
                );

        return StadiumMapper.toResponse(stadium);
    }

    // UPDATE
    @Transactional
    public StadiumResponse updateStadium(
            Long id,
            StadiumRequest request) {

        Stadium stadium = stadiumRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Stadium with ID " + id + " not found"
                        )
                );

        boolean duplicate = stadiumRepository
                .existsByNameIgnoreCaseAndCityIgnoreCaseAndCountryIgnoreCase(
                        request.name(),
                        request.city(),
                        request.country()
                );

        if (duplicate &&
                !(stadium.getName().equalsIgnoreCase(request.name())
                        && stadium.getCity().equalsIgnoreCase(request.city())
                        && stadium.getCountry().equalsIgnoreCase(request.country()))) {

            throw new DuplicateResourceException(
                    "Another stadium already exists with these details"
            );
        }

        stadium.setName(request.name());
        stadium.setCity(request.city());
        stadium.setCountry(request.country());
        stadium.setCapacity(request.capacity());

        Stadium updated = stadiumRepository.save(stadium);

        return StadiumMapper.toResponse(updated);
    }

    // DELETE
    @Transactional
    public void deleteStadium(Long id) {

        Stadium stadium = stadiumRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Stadium with ID " + id + " not found"
                        )
                );

        stadiumRepository.delete(stadium);
    }

    // FILTER BY CITY
    @Transactional(readOnly = true)
    public List<StadiumResponse> getStadiumsByCity(String city) {

        return stadiumRepository.findByCityIgnoreCase(city)
                .stream()
                .map(StadiumMapper::toResponse)
                .toList();
    }
}
