package com.example.ride_service.model;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ride_status_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RideStatusHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id", updatable = false, nullable = false)
	private UUID id;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ride_id", nullable = false)
    private Ride ride;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "old_status", nullable = false, length = 20)
	@Builder.Default
	private RideStatus oldStatus = RideStatus.SEARCHING;

	@Enumerated(EnumType.STRING)
	@Column(name = "new_status", nullable = false, length = 20)
	@Builder.Default
	private RideStatus newStatus = RideStatus.SEARCHING;
	
	@CreationTimestamp
    @Column(name = "changed_at", nullable = false)
    private OffsetDateTime changedAt;
}
