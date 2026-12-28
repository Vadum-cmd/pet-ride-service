package com.example.ride_service.dto.external.response;

import java.util.UUID;

import com.example.ride_service.model.UserStatus;

public record UserExternalResponse(
	UUID id,
	UserStatus userStatus
) {}
