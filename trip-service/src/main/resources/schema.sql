CREATE TABLE IF NOT EXISTS vehicles (
                                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        registration VARCHAR(50) NOT NULL UNIQUE,
    type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    odometer_km BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
    );

CREATE TABLE IF NOT EXISTS drivers (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                       name VARCHAR(100) NOT NULL,
    license_no VARCHAR(100) NOT NULL UNIQUE,
    license_class VARCHAR(30),
    expiry_date DATE
    );

CREATE TABLE IF NOT EXISTS routes (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      name VARCHAR(150) NOT NULL
    );

CREATE TABLE IF NOT EXISTS route_stops (
                                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                           route_id BIGINT NOT NULL,
                                           stop_order INT NOT NULL,
                                           place VARCHAR(150) NOT NULL,
    distance_from_previous_km INT NOT NULL,

    CONSTRAINT fk_route_stops_route
    FOREIGN KEY (route_id) REFERENCES routes(id),

    CONSTRAINT uk_route_stop_order
    UNIQUE (route_id, stop_order)
    );

CREATE TABLE IF NOT EXISTS trips (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     reference VARCHAR(30) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL,
    planned_start DATETIME NOT NULL,
    actual_start DATETIME,
    actual_end DATETIME,
    start_odometer BIGINT,
    end_odometer BIGINT,
    distance_km BIGINT,
    idempotency_key VARCHAR(255) UNIQUE,

    vehicle_id BIGINT NOT NULL,
    driver_id BIGINT NOT NULL,
    route_id BIGINT NOT NULL,

    CONSTRAINT fk_trip_vehicle
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),

    CONSTRAINT fk_trip_driver
    FOREIGN KEY (driver_id) REFERENCES drivers(id),

    CONSTRAINT fk_trip_route
    FOREIGN KEY (route_id) REFERENCES routes(id),

    INDEX idx_trip_vehicle_status (vehicle_id, status),
    INDEX idx_trip_driver_status (driver_id, status)
    );