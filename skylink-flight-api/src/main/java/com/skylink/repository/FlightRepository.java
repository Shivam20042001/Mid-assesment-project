package com.skylink.repository;

import com.skylink.entity.Flight;
import com.skylink.enums.FlightStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findBySourceAirportAndDestinationAirportAndDepartureTimeBetweenAndStatus(
            String sourceAirport,
            String destinationAirport,
            LocalDateTime start,
            LocalDateTime end,
            FlightStatus status
    );
}
