package com.skylink.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public class BookingRequest {

    @NotNull
    private Long userId;

    public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getFlightId() {
		return flightId;
	}

	public void setFlightId(Long flightId) {
		this.flightId = flightId;
	}

	public Integer getSeatCount() {
		return seatCount;
	}

	public void setSeatCount(Integer seatCount) {
		this.seatCount = seatCount;
	}

	public List<PassengerRequest> getPassengers() {
		return passengers;
	}

	public void setPassengers(List<PassengerRequest> passengers) {
		this.passengers = passengers;
	}

	@NotNull
    private Long flightId;

    @NotNull
    private Integer seatCount;

    @NotNull
    private List<PassengerRequest> passengers;

    // getters and setters
}
