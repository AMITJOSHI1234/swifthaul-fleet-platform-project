package com.swifthaul.trip.repository;

import com.swifthaul.trip.domain.Route;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, Long> {
}
