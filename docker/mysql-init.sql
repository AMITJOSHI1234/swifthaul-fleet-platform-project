-- Runs only the FIRST time the MySQL container starts with an empty volume.
-- To run it again: docker compose down -v && docker compose up -d
CREATE DATABASE IF NOT EXISTS swifthaul_trips;
CREATE DATABASE IF NOT EXISTS swifthaul_maintenance;
CREATE DATABASE IF NOT EXISTS swifthaul_trips_test;
CREATE DATABASE IF NOT EXISTS swifthaul_maintenance_test;
