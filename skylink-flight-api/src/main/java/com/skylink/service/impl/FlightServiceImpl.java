package com.skylink.service.impl;

import com.skylink.dto.FlightResponse;
import com.skylink.entity.Flight;
import com.skylink.enums.FlightStatus;
import com.skylink.exception.ResourceNotFoundException;
import com.skylink.repository.FlightRepository;
import com.skylink.service.FlightService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    public FlightServiceImpl(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    @Override
    public Flight createFlight(Flight flight) {
        flight.setAvailableSeats(flight.getTotalSeats());
        flight.setStatus(FlightStatus.ACTIVE);
        return flightRepository.save(flight);
    }

    @Override
    public Flight updateFlight(Long id, Flight flight) {
        Flight existing = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found"));

        existing.setFlightNumber(flight.getFlightNumber());
        existing.setAirline(flight.getAirline());
        existing.setSourceAirport(flight.getSourceAirport());
        existing.setDestinationAirport(flight.getDestinationAirport());
        existing.setDepartureTime(flight.getDepartureTime());
        existing.setArrivalTime(flight.getArrivalTime());
        existing.setTotalSeats(flight.getTotalSeats());
        existing.setFarePerSeat(flight.getFarePerSeat());
        // availableSeats you can adjust carefully in real life

        return flightRepository.save(existing);
    }

    @Override
    public void deleteFlight(Long id) {
        flightRepository.deleteById(id);
    }

    @Override
    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    @Override
    public Flight enableFlight(Long id, boolean enable) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found"));
        flight.setStatus(enable ? FlightStatus.ACTIVE : FlightStatus.INACTIVE);
        return flightRepository.save(flight);
    }

    @Override
    public List<FlightResponse> searchFlights(String source, String dest, LocalDate journeyDate, String airline) {
        LocalDateTime start = journeyDate.atStartOfDay();
        LocalDateTime end = journeyDate.atTime(23, 59, 59);

        List<Flight> flights = flightRepository
                .findBySourceAirportAndDestinationAirportAndDepartureTimeBetweenAndStatus(
                        source, dest, start, end, FlightStatus.ACTIVE
                );

        if (airline != null && !airline.isBlank()) {
            flights = flights.stream()
                    .filter(f -> airline.equalsIgnoreCase(f.getAirline()))
                    .toList();
        }

        return flights.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private FlightResponse toResponse(Flight flight) {
        FlightResponse res = new FlightResponse();
        res.setId(flight.getId());
        res.setFlightNumber(flight.getFlightNumber());
        res.setAirline(flight.getAirline());
        res.setSourceAirport(flight.getSourceAirport());
        res.setDestinationAirport(flight.getDestinationAirport());
        res.setDepartureTime(flight.getDepartureTime());
        res.setArrivalTime(flight.getArrivalTime());
        res.setRemainingSeats(flight.getAvailableSeats());
        res.setBaseFare(flight.getFarePerSeat());
        return res;
    }
}
