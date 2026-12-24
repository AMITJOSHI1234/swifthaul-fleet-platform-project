-- Insert vehicles

INSERT IGNORE INTO vehicles
(id, registration, type, status, odometer_km, version)
VALUES
(1, 'MP04AB1234', 'TRUCK', 'AVAILABLE', 45000, 0),
(2, 'MP04CD5678', 'VAN', 'AVAILABLE', 25000, 0),
(3, 'MP04EF9012', 'TRAILER', 'AVAILABLE', 60000, 0);


-- Insert drivers

INSERT IGNORE INTO drivers
(id, name, license_no, license_class, expiry_date)
VALUES
(1, 'Rahul Sharma', 'DL10001234', 'HEAVY', '2030-12-31'),
(2, 'Amit Verma', 'DL20005678', 'HEAVY', '2025-06-30');


-- Insert route

INSERT IGNORE INTO routes
(id, name)
VALUES
(1, 'Bhopal to Indore');


-- Insert route stops

INSERT IGNORE INTO route_stops
(id, route_id, stop_order, place, distance_from_previous_km)
VALUES
(1, 1, 1, 'Bhopal', 0),
(2, 1, 2, 'Sehore', 40),
(3, 1, 3, 'Indore', 110);