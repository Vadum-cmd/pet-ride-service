package com.example.ride_service.dto.request;

import com.example.ride_service.model.RideStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateRideStatusRequest(
	@NotNull(message = "Ride status is required")
	RideStatus rideStatus
) {}
