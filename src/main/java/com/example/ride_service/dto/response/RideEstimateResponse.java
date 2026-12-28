package com.example.ride_service.dto.response;

import java.math.BigDecimal;

import com.example.ride_service.model.CarClass;

public record RideEstimateResponse(
	BigDecimal distanceKm,
	BigDecimal price,
	CarClass carClass
) {}
