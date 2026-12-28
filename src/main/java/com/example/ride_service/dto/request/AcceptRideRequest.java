package com.example.ride_service.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record AcceptRideRequest(
	@NotNull(message = "Driver ID is required")
	UUID driverId
) {}
