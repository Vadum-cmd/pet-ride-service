package com.example.ride_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.ride_service.model.Ride;
import com.example.ride_service.model.RideStatus;

@Repository
public interface RideRepository extends JpaRepository<Ride, UUID> {
	List<Ride> findAllByRideStatusOrderByCreatedAtDesc(RideStatus status);
	
	List<Ride> findAllByPassengerIdOrderByCreatedAtDesc(UUID passengerId);
	
	List<Ride> findAllByDriverIdOrderByCreatedAtDesc(UUID driverId);
}
