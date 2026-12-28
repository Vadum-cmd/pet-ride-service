package com.example.ride_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.ride_service.dto.request.CreateRideRequest;
import com.example.ride_service.dto.response.RideResponse;
import com.example.ride_service.model.Ride;

@Mapper(componentModel = "spring")
public interface RideMapper {
	RideResponse toResponse(Ride ride);
	
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "driverId", ignore = true)
	@Mapping(target = "distanceKm", ignore = true)
	@Mapping(target = "price", ignore = true)
	@Mapping(target = "rideStatus", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	Ride toEntity(CreateRideRequest request);
}
