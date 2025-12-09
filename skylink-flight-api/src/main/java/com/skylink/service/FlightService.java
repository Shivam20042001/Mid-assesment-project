package com.skylink.service;

import com.skylink.dto.FlightResponse;
import com.skylink.entity.Flight;

import java.time.LocalDate;
import java.util.List;

public interface FlightService {

    Flight createFlight(Flight flight);

    Flight updateFlight(Long id, Flight flight);

    void deleteFlight(Long id);

    List<Flight> getAllFlights();

    Flight enableFlight(Long id, boolean enable);

    List<FlightResponse> searchFlights(String source, String dest, LocalDate journeyDate, String airline);
}
