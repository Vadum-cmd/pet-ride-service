package com.example.ride_service.client;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.example.ride_service.dto.external.response.UserExternalResponse;
import com.example.ride_service.exception.ResourceNotFoundException;
import com.example.ride_service.exception.ServiceUnavailableException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class UserServiceClient {
	private final RestClient restClient;

	public UserServiceClient(@Qualifier("userServiceRestClient") RestClient restClient) {
		this.restClient = restClient;
	}
	
	public UserExternalResponse getUserById(UUID userId) {
		log.debug("Fetching user {} from user-service", userId);
		try {
			return restClient.get()
					.uri("/api/users/{id}", userId)
					.retrieve()
					.onStatus(status -> status.value() == 404, (req, res) -> {
						throw new ResourceNotFoundException("User not found with id: " + userId);
					})
					.onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
						throw new ServiceUnavailableException("user-service returned server error: " + res.getStatusCode());
					})
					.body(UserExternalResponse.class);
		} catch (ResourceAccessException ex) {
			throw new ServiceUnavailableException("user-service is unavailable: " + ex.getMessage());
		}
	}
}
