package com.swifthaul.trip.repository;

import com.swifthaul.trip.domain.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<Driver, Long> {
}
