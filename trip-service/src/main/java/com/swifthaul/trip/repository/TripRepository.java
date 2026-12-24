package com.swifthaul.trip.repository;

import com.swifthaul.trip.domain.Trip;
import com.swifthaul.trip.domain.TripStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip,Long> {

    Optional<Trip> findByIdempotencyKey(String idempotencyKey);

    boolean existsByDriverIdAndStatus(Long driverId, TripStatus status);

    @EntityGraph(attributePaths = {
            "vehicle",
            "driver",
            "route"
    })
    @Query("""
        SELECT t FROM Trip t
        WHERE (:status IS NULL OR t.status = :status)
        AND (:vehicleId IS NULL OR t.vehicle.id = :vehicleId)
    """)
    Page<Trip> searchTrips(
            @Param("status") TripStatus status,
            @Param("vehicleId") Long vehicleId,
            Pageable pageable
    );
}
