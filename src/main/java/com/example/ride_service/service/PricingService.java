package com.example.ride_service.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

import com.example.ride_service.model.CarClass;

@Service
public class PricingService {
	private static final double EARTH_RADIUS_KM = 6371.0;
	private static final BigDecimal BASE_FARE = new BigDecimal("50.00");
	private static final BigDecimal PRICE_PER_KM = new BigDecimal("12.00");
	
	public BigDecimal calculateDistanceKm(BigDecimal pickupLat, BigDecimal pickupLng, BigDecimal dropoffLat, BigDecimal dropoffLng) {
		double lat1 = Math.toRadians(pickupLat.doubleValue());
		double lat2 = Math.toRadians(dropoffLat.doubleValue());

		double deltaPhi = Math.toRadians(dropoffLat.doubleValue() - pickupLat.doubleValue());
		double deltaLam = Math.toRadians(dropoffLng.doubleValue() - pickupLng.doubleValue());

		double a = Math.pow(Math.sin(deltaPhi / 2), 2) + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(deltaLam / 2), 2);
		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

		return BigDecimal.valueOf(EARTH_RADIUS_KM * c).setScale(2, RoundingMode.HALF_UP);
	}

	public BigDecimal calculatePrice(BigDecimal distanceKm, CarClass carClass) {
		BigDecimal multiplier = switch (carClass) {
			case ECONOMY -> BigDecimal.valueOf(1.0);
			case COMFORT -> BigDecimal.valueOf(1.3);
			case BUSINESS -> BigDecimal.valueOf(1.8);
		};

		return BASE_FARE.add(distanceKm.multiply(PRICE_PER_KM)).multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
	}
}
