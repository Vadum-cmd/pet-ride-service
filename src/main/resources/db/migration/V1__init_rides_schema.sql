CREATE TABLE IF NOT EXISTS rides (
	id UUID PRIMARY KEY,
	passenger_id UUID NOT NULL,
	driver_id UUID,
	pickup_address VARCHAR(500) NOT NULL,
	pickup_lat DECIMAL(9, 6) NOT NULL,
	pickup_lng DECIMAL(9, 6) NOT NULL,
	dropoff_address VARCHAR(500) NOT NULL,
	dropoff_lat DECIMAL(9, 6) NOT NULL,
	dropoff_lng DECIMAL(9, 6) NOT NULL,
	car_class VARCHAR(20) NOT NULL DEFAULT 'ECONOMY'
		CHECK(car_class in ('ECONOMY', 'COMFORT', 'BUSINESS')),
	distance_km NUMERIC(9, 2) NOT NULL,
	price NUMERIC(9, 2) NOT NULL,
	status VARCHAR(20) NOT NULL DEFAULT 'SEARCHING'
		CHECK(status in ('SEARCHING', 'ACCEPTED', 'ARRIVED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
	created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ride_status_history (
	id UUID PRIMARY KEY,
	ride_id UUID NOT NULL,
	old_status VARCHAR(20) NOT NULL DEFAULT 'SEARCHING'
		CHECK(old_status in ('SEARCHING', 'ACCEPTED', 'ARRIVED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
	new_status VARCHAR(20) NOT NULL DEFAULT 'SEARCHING'
		CHECK(new_status in ('SEARCHING', 'ACCEPTED', 'ARRIVED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
	changed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
	
	CONSTRAINT fk_rides
        FOREIGN KEY (ride_id)
        REFERENCES rides (id)
        ON DELETE CASCADE
);


CREATE INDEX idx_rides_passenger_id ON rides(passenger_id);
CREATE INDEX idx_rides_driver_id ON rides(driver_id);
CREATE INDEX idx_rides_status ON rides(status);
CREATE INDEX idx_ride_status_history_ride_id ON ride_status_history(ride_id);
