package com.skylink.service.impl;

import com.skylink.dto.BookingRequest;
import com.skylink.dto.BookingResponse;
import com.skylink.dto.PassengerRequest;
import com.skylink.entity.Booking;
import com.skylink.entity.Flight;
import com.skylink.entity.Passenger;
import com.skylink.entity.User;
import com.skylink.enums.BookingStatus;
import com.skylink.enums.PaymentStatus;
import com.skylink.exception.BadRequestException;
import com.skylink.exception.ResourceNotFoundException;
import com.skylink.repository.BookingRepository;
import com.skylink.repository.FlightRepository;
import com.skylink.repository.UserRepository;
import com.skylink.service.BookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final FlightRepository flightRepository;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              UserRepository userRepository,
                              FlightRepository flightRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.flightRepository = flightRepository;
    }

    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found"));

        if (flight.getAvailableSeats() < request.getSeatCount()) {
            throw new BadRequestException("Not enough seats available");
        }

        // Decrease available seats (seat locking)
        flight.setAvailableSeats(flight.getAvailableSeats() - request.getSeatCount());
        flightRepository.save(flight);

        Booking booking = new Booking();
        booking.setCustomer(user);
        booking.setFlight(flight);
        booking.setSeatCount(request.getSeatCount());
        booking.setPnr("PNR-" + UUID.randomUUID().toString().substring(0, 8));

        // Simulate payment: PENDING -> CONFIRMED
        booking.setPaymentStatus(PaymentStatus.CONFIRMED);
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        List<Passenger> passengers = new ArrayList<>();
        for (PassengerRequest pReq : request.getPassengers()) {
            Passenger passenger = new Passenger();
            passenger.setFullName(pReq.getFullName());
            passenger.setAge(pReq.getAge());
            passenger.setGender(pReq.getGender());
            passenger.setIdProofType(pReq.getIdProofType());
            passenger.setIdProofNumber(pReq.getIdProofNumber());
            passenger.setBooking(booking);
            passengers.add(passenger);
        }
        booking.setPassengers(passengers);

        Booking saved = bookingRepository.save(booking);
        return toResponse(saved);
    }

    @Override
    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return toResponse(booking);
    }

    @Override
    public List<BookingResponse> getBookingsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Booking> bookings = bookingRepository.findByCustomer(user);

        return bookings.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking already cancelled");
        }

        // Release seats
        Flight flight = booking.getFlight();
        flight.setAvailableSeats(flight.getAvailableSeats() + booking.getSeatCount());
        flightRepository.save(flight);

        booking.setBookingStatus(BookingStatus.CANCELLED);
        booking.setPaymentStatus(PaymentStatus.FAILED); // or partial refund logic

        Booking saved = bookingRepository.save(booking);
        return toResponse(saved);
    }

    private BookingResponse toResponse(Booking booking) {
        BookingResponse res = new BookingResponse();
        res.setId(booking.getId());
        res.setPnr(booking.getPnr());
        res.setUserId(booking.getCustomer().getId());
        res.setFlightId(booking.getFlight().getId());
        res.setSeatCount(booking.getSeatCount());
        res.setBookingStatus(booking.getBookingStatus());
        res.setPaymentStatus(booking.getPaymentStatus());
        res.setCreatedAt(booking.getCreatedAt());

        List<PassengerRequest> passengerDtos = new ArrayList<>();
        for (Passenger p : booking.getPassengers()) {
            PassengerRequest dto = new PassengerRequest();
            dto.setFullName(p.getFullName());
            dto.setAge(p.getAge());
            dto.setGender(p.getGender());
            dto.setIdProofType(p.getIdProofType());
            dto.setIdProofNumber(p.getIdProofNumber());
            passengerDtos.add(dto);
        }
        res.setPassengers(passengerDtos);

        return res;
    }
}
