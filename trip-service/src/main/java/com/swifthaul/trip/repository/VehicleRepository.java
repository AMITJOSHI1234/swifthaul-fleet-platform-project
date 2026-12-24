package com.swifthaul.trip.repository;

import com.swifthaul.trip.domain.Vehicle;
import com.swifthaul.trip.domain.VehicleStatus;
import com.swifthaul.trip.domain.VehicleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<Vehicle,Long> {

    @Query("""
        SELECT v FROM Vehicle v
        WHERE (:type IS NULL OR v.type = :type)
        AND (:status IS NULL OR v.status = :status)
    """)
    Page<Vehicle> searchVehicles(
            @Param("type")VehicleType type,
            @Param("status") VehicleStatus status,
            Pageable pageable
            );
}
