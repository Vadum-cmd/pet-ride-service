package com.example.ride_service.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.example.ride_service.model.CarClass;
import com.example.ride_service.model.RideStatus;

public record RideResponse(
	UUID id,
	UUID passengerId,
	UUID driverId,
	String pickupAddress,
	BigDecimal pickupLat,
	BigDecimal pickupLng,
	String dropoffAddress,
	BigDecimal dropoffLat,
	BigDecimal dropoffLng,
	CarClass carClass,
	BigDecimal distanceKm,
	BigDecimal price,
	RideStatus rideStatus,
	OffsetDateTime createdAt
) {}