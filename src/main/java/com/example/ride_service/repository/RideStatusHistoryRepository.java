package com.example.ride_service.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.ride_service.model.RideStatusHistory;

@Repository
public interface RideStatusHistoryRepository extends JpaRepository<RideStatusHistory, UUID> {}
