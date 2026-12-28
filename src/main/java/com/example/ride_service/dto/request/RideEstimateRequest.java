package com.example.ride_service.dto.request;

import java.math.BigDecimal;

import com.example.ride_service.model.CarClass;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RideEstimateRequest(
	@NotNull(message = "Pick-up latitude is required")
	@DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
	@DecimalMax(value = "90.0", message = "Latitude must be <= 90")
	BigDecimal pickupLat,
			
	@NotNull(message = "Pick-up longitude is required")
	@DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
	@DecimalMax(value = "180.0", message = "Longitude must be <= 180")
	BigDecimal pickupLng,
	
	@NotNull(message = "Drop-off latitude is required")
	@DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
	@DecimalMax(value = "90.0", message = "Latitude must be <= 90")
	BigDecimal dropoffLat,
		
	@NotNull(message = "Drop-off longitude is required")
	@DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
	@DecimalMax(value = "180.0", message = "Longitude must be <= 180")
	BigDecimal dropoffLng,
	
	@NotNull(message = "Car class is required")
	CarClass carClass
) {}
