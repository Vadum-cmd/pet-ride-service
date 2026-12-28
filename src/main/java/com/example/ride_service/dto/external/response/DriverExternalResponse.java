package com.example.ride_service.dto.external.response;

import java.util.UUID;

import com.example.ride_service.model.CarClass;
import com.example.ride_service.model.VerificationStatus;

public record DriverExternalResponse(
	UUID id,
	boolean isOnline,
	VerificationStatus verificationStatus,
	VehicleExternalResponse vehicle
) {
	public record VehicleExternalResponse(
		UUID id,
		CarClass carClass
	) {}
}