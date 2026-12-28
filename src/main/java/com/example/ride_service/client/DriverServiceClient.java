package com.example.ride_service.client;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.example.ride_service.dto.external.response.DriverExternalResponse;
import com.example.ride_service.exception.ResourceNotFoundException;
import com.example.ride_service.exception.ServiceUnavailableException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DriverServiceClient {
	private final RestClient restClient;
	
	public DriverServiceClient(@Qualifier("driverServiceRestClient") RestClient restClient) {
		this.restClient = restClient;
	}
	
	public DriverExternalResponse getDriverById(UUID driverId) {
		log.debug("Fetching driver {} from driver-service", driverId);
		try {
			return restClient.get()
					.uri("/api/drivers/{id}", driverId)
					.retrieve()
					.onStatus(status -> status.value() == 404, (req, res) -> {
						throw new ResourceNotFoundException("Driver not found with id: " + driverId);
					})
					.onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
						throw new ServiceUnavailableException("driver-service returned server error: " + res.getStatusCode());
					})
					.body(DriverExternalResponse.class);
		} catch (ResourceAccessException ex) {
			throw new ServiceUnavailableException("driver-service is unavailable: " + ex.getMessage());
		}
	}
}
