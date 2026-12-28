package com.example.ride_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ride_service.dto.request.AcceptRideRequest;
import com.example.ride_service.dto.request.CreateRideRequest;
import com.example.ride_service.dto.request.RideEstimateRequest;
import com.example.ride_service.dto.request.UpdateRideStatusRequest;
import com.example.ride_service.dto.response.RideEstimateResponse;
import com.example.ride_service.dto.response.RideResponse;
import com.example.ride_service.service.RideService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
@Tag(name = "Rides", description = "Endpoints for ride estimation, creation, acceptance, and status management")
public class RideController {
	private final RideService rideService;

	@Operation(summary = "Estimate ride distance and price")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Ride estimate calculated successfully"),
		@ApiResponse(responseCode = "400", description = "Invalid coordinates or car class")
	})
	@PostMapping("/estimate")
	public ResponseEntity<RideEstimateResponse> estimateRide(@Valid @RequestBody RideEstimateRequest request) {
		log.info("POST /api/rides/estimate - carClass={}", request.carClass());
		return ResponseEntity.ok(rideService.estimateRide(request));
	}

	@Operation(summary = "Create a new ride order")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Ride created successfully"),
		@ApiResponse(responseCode = "400", description = "Validation error"),
		@ApiResponse(responseCode = "403", description = "Passenger is not active"),
		@ApiResponse(responseCode = "404", description = "Passenger not found"),
		@ApiResponse(responseCode = "503", description = "user-service is unavailable")
	})
	@PostMapping
	public ResponseEntity<RideResponse> createRide(@Valid @RequestBody CreateRideRequest request) {
		log.info("POST /api/rides - passengerId={}, carClass={}", request.passengerId(), request.carClass());
		return ResponseEntity.status(HttpStatus.CREATED).body(rideService.createRide(request));
	}

	@Operation(summary = "Get all rides currently searching for a driver")
	@ApiResponse(responseCode = "200", description = "List of searching rides returned")
	@GetMapping("/searching")
	public ResponseEntity<List<RideResponse>> getSearchingRides() {
		log.info("GET /api/rides/searching");
		return ResponseEntity.ok(rideService.getSearchingRides());
	}

	@Operation(summary = "Accept a searching ride by a driver")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Ride accepted successfully"),
		@ApiResponse(responseCode = "403", description = "Driver is not verified"),
		@ApiResponse(responseCode = "404", description = "Ride or driver not found"),
		@ApiResponse(responseCode = "409", description = "Ride not in SEARCHING status, driver offline, or vehicle class mismatch"),
		@ApiResponse(responseCode = "503", description = "driver-service is unavailable")
	})
	@PostMapping("/{rideId}/accept")
	public ResponseEntity<RideResponse> acceptRide(@PathVariable("rideId") UUID rideId, @Valid @RequestBody AcceptRideRequest request) {
		log.info("POST /api/rides/{}/accept - driverId={}", rideId, request.driverId());
		return ResponseEntity.ok(rideService.acceptRide(rideId, request));
	}

	@Operation(summary = "Update ride status (ACCEPTED -> ARRIVED -> IN_PROGRESS -> COMPLETED)")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Ride status updated successfully"),
		@ApiResponse(responseCode = "400", description = "Validation error"),
		@ApiResponse(responseCode = "404", description = "Ride not found"),
		@ApiResponse(responseCode = "409", description = "Invalid status transition")
	})
	@PatchMapping("/{rideId}/status")
	public ResponseEntity<RideResponse> updateRideStatus(@PathVariable("rideId") UUID rideId, @Valid @RequestBody UpdateRideStatusRequest request) {
		log.info("PATCH /api/rides/{}/status - newStatus={}", rideId, request.rideStatus());
		return ResponseEntity.ok(rideService.updateRideStatus(rideId, request));
	}

	@Operation(summary = "Cancel a ride")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Ride cancelled successfully"),
		@ApiResponse(responseCode = "404", description = "Ride not found"),
		@ApiResponse(responseCode = "409", description = "Cannot cancel ride in current status")
	})
	@PostMapping("/{rideId}/cancel")
	public ResponseEntity<RideResponse> cancelRide(@PathVariable("rideId") UUID rideId) {
		log.info("POST /api/rides/{}/cancel", rideId);
		return ResponseEntity.ok(rideService.cancelRide(rideId));
	}

	@Operation(summary = "Get ride history for a passenger")
	@ApiResponse(responseCode = "200", description = "Passenger ride history returned")
	@GetMapping("/passenger/{passengerId}")
	public ResponseEntity<List<RideResponse>> getPassengerRides(@PathVariable("passengerId") UUID passengerId) {
		log.info("GET /api/rides/passenger/{}", passengerId);
		return ResponseEntity.ok(rideService.getPassengerRides(passengerId));
	}

	@Operation(summary = "Get ride history for a driver")
	@ApiResponse(responseCode = "200", description = "Driver ride history returned")
	@GetMapping("/driver/{driverId}")
	public ResponseEntity<List<RideResponse>> getDriverRides(@PathVariable("driverId") UUID driverId) {
		log.info("GET /api/rides/driver/{}", driverId);
		return ResponseEntity.ok(rideService.getDriverRides(driverId));
	}
}
