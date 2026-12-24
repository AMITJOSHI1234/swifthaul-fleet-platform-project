package com.swifthaul.trip.web.dto;

import com.swifthaul.trip.domain.Vehicle;
import com.swifthaul.trip.domain.VehicleStatus;
import com.swifthaul.trip.domain.VehicleType;

public record VehicleResponse(
        Long id,
        String registration,
        VehicleType type,
        VehicleStatus status,
        long odometerKm
) {

    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getRegistration(),
                vehicle.getType(),
                vehicle.getStatus(),
                vehicle.getOdometerKm()
    );
    }

}
