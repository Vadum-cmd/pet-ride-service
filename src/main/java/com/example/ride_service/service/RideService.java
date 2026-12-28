package com.example.ride_service.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ride_service.client.DriverServiceClient;
import com.example.ride_service.client.UserServiceClient;
import com.example.ride_service.dto.external.response.DriverExternalResponse;
import com.example.ride_service.dto.external.response.UserExternalResponse;
import com.example.ride_service.dto.request.AcceptRideRequest;
import com.example.ride_service.dto.request.CreateRideRequest;
import com.example.ride_service.dto.request.RideEstimateRequest;
import com.example.ride_service.dto.request.UpdateRideStatusRequest;
import com.example.ride_service.dto.response.RideEstimateResponse;
import com.example.ride_service.dto.response.RideResponse;
import com.example.ride_service.exception.ConflictException;
import com.example.ride_service.exception.ForbiddenException;
import com.example.ride_service.exception.ResourceNotFoundException;
import com.example.ride_service.mapper.RideMapper;
import com.example.ride_service.model.Ride;
import com.example.ride_service.model.RideStatus;
import com.example.ride_service.model.RideStatusHistory;
import com.example.ride_service.model.UserStatus;
import com.example.ride_service.model.VerificationStatus;
import com.example.ride_service.repository.RideRepository;
import com.example.ride_service.repository.RideStatusHistoryRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RideService {
	private final RideRepository rideRepository;
	private final RideStatusHistoryRepository historyRepository;
	
	private final RideMapper rideMapper;
	
	private final PricingService pricingService;
	
	private final UserServiceClient userServiceClient;
	private final DriverServiceClient driverServiceClient;

	public RideEstimateResponse estimateRide(RideEstimateRequest request) {
		BigDecimal distanceKm = pricingService.calculateDistanceKm(request.pickupLat(), request.pickupLng(), request.dropoffLat(), request.dropoffLng());
		BigDecimal price = pricingService.calculatePrice(distanceKm, request.carClass());
		return new RideEstimateResponse(distanceKm, price, request.carClass());
	}

	@Transactional
	public RideResponse createRide(CreateRideRequest request) {
		UserExternalResponse passenger = userServiceClient.getUserById(request.passengerId());
		if (passenger.userStatus() != UserStatus.ACTIVE) {
			throw new ForbiddenException("Passenger is not active and cannot order a ride");
		}

		BigDecimal distanceKm = pricingService.calculateDistanceKm(request.pickupLat(), request.pickupLng(), request.dropoffLat(), request.dropoffLng());
		BigDecimal price = pricingService.calculatePrice(distanceKm, request.carClass());

		Ride ride = rideMapper.toEntity(request);
		ride.setDistanceKm(distanceKm);
		ride.setPrice(price);
		ride.setRideStatus(RideStatus.SEARCHING);

		Ride savedRide = rideRepository.save(ride);
		log.info("Created ride {} for passenger {} (distance={} km, price={})", savedRide.getId(), savedRide.getPassengerId(), distanceKm, price);

		return rideMapper.toResponse(savedRide);
	}

	@Transactional(readOnly = true)
	public List<RideResponse> getSearchingRides() {
		return rideRepository.findAllByRideStatusOrderByCreatedAtDesc(RideStatus.SEARCHING)
				.stream()
				.map(rideMapper::toResponse)
				.toList();
	}

	@Transactional
	public RideResponse acceptRide(UUID rideId, AcceptRideRequest request) {
		Ride ride = findRideOrThrow(rideId);
		if (ride.getRideStatus() != RideStatus.SEARCHING) {
			throw new ConflictException("Ride is not in SEARCHING status");
		}

		DriverExternalResponse driver = driverServiceClient.getDriverById(request.driverId());
		if (driver.verificationStatus() != VerificationStatus.VERIFIED) {
			throw new ForbiddenException("Driver is not verified");
		}
		if (!driver.isOnline()) {
			throw new ConflictException("Driver is currently offline");
		}
		if (driver.vehicle() == null || driver.vehicle().carClass() != ride.getCarClass()) {
			throw new ConflictException("Driver vehicle class does not match ride car class");
		}

		RideStatus oldStatus = ride.getRideStatus();
		ride.setDriverId(driver.id());
		ride.setRideStatus(RideStatus.ACCEPTED);

		Ride savedRide = rideRepository.save(ride);
		recordStatusHistory(savedRide, oldStatus, RideStatus.ACCEPTED);

		log.info("Ride {} accepted by driver {}", savedRide.getId(), driver.id());
		return rideMapper.toResponse(savedRide);
	}

	@Transactional
	public RideResponse updateRideStatus(UUID rideId, UpdateRideStatusRequest request) {
		Ride ride = findRideOrThrow(rideId);
		RideStatus current = ride.getRideStatus();
		RideStatus target = request.rideStatus();

		if (!isValidTransition(current, target)) {
			throw new ConflictException("Invalid status transition from " + current + " to " + target);
		}

		ride.setRideStatus(target);
		Ride savedRide = rideRepository.save(ride);
		recordStatusHistory(savedRide, current, target);

		log.info("Ride {} status changed: {} -> {}", savedRide.getId(), current, target);
		return rideMapper.toResponse(savedRide);
	}

	@Transactional
	public RideResponse cancelRide(UUID rideId) {
		Ride ride = findRideOrThrow(rideId);
		RideStatus current = ride.getRideStatus();

		if (current == RideStatus.IN_PROGRESS || current == RideStatus.COMPLETED || current == RideStatus.CANCELLED) {
			throw new ConflictException("Cannot cancel ride in status " + current);
		}

		ride.setRideStatus(RideStatus.CANCELLED);
		Ride savedRide = rideRepository.save(ride);
		recordStatusHistory(savedRide, current, RideStatus.CANCELLED);

		log.info("Ride {} cancelled (previous status: {})", savedRide.getId(), current);
		return rideMapper.toResponse(savedRide);
	}

	@Transactional(readOnly = true)
	public List<RideResponse> getPassengerRides(UUID passengerId) {
		return rideRepository.findAllByPassengerIdOrderByCreatedAtDesc(passengerId)
				.stream()
				.map(rideMapper::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<RideResponse> getDriverRides(UUID driverId) {
		return rideRepository.findAllByDriverIdOrderByCreatedAtDesc(driverId)
				.stream()
				.map(rideMapper::toResponse)
				.toList();
	}

	private Ride findRideOrThrow(UUID rideId) {
		return rideRepository.findById(rideId)
				.orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));
	}

	private boolean isValidTransition(RideStatus current, RideStatus target) {
		return (current == RideStatus.ACCEPTED && target == RideStatus.ARRIVED) 
				|| (current == RideStatus.ARRIVED && target == RideStatus.IN_PROGRESS)
				|| (current == RideStatus.IN_PROGRESS && target == RideStatus.COMPLETED);
	}

	private void recordStatusHistory(Ride ride, RideStatus oldStatus, RideStatus newStatus) {
		RideStatusHistory history = RideStatusHistory.builder()
				.ride(ride)
				.oldStatus(oldStatus)
				.newStatus(newStatus)
				.build();
		historyRepository.save(history);
	}
}
