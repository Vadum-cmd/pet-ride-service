package com.example.ride_service.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rides")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ride {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id", updatable = false, nullable = false)
	private UUID id;
	
	@Column(name = "passenger_id", nullable = false)
	private UUID passengerId;
	
	@Column(name = "driver_id")
	private UUID driverId;
	
	@Column(name = "pickup_address", nullable = false)
	private String pickupAddress;
	
	@Column(name = "pickup_lat", precision = 9, scale = 6, nullable = false)
	private BigDecimal pickupLat;
	
	@Column(name = "pickup_lng", precision = 9, scale = 6, nullable = false)
	private BigDecimal pickupLng;
	
	@Column(name = "dropoff_address", nullable = false)
	private String dropoffAddress;
	
	@Column(name = "dropoff_lat", precision = 9, scale = 6, nullable = false)
	private BigDecimal dropoffLat;
	
	@Column(name = "dropoff_lng", precision = 9, scale = 6, nullable = false)
	private BigDecimal dropoffLng;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "car_class", nullable = false, length = 20)
	@Builder.Default
	private CarClass carClass = CarClass.ECONOMY;
	
	@Column(name = "distance_km", precision = 9, scale = 2)
	private BigDecimal distanceKm;
	
	@Column(name = "price", precision = 9, scale = 2)
	private BigDecimal price;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	@Builder.Default
	private RideStatus rideStatus = RideStatus.SEARCHING;
	
	@CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
	private OffsetDateTime createdAt;
}
