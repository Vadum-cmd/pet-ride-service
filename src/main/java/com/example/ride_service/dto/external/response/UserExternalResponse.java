package com.example.ride_service.dto.external.response;

import java.util.UUID;

import com.example.ride_service.model.UserStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

public record UserExternalResponse(
	UUID id,
	@JsonProperty("status")
	UserStatus userStatus
) {}
