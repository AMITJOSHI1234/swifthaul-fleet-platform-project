package com.swifthaul.trip.web.dto;

import com.swifthaul.trip.domain.Trip;
import com.swifthaul.trip.domain.TripStatus;

import java.time.LocalDateTime;

public record TripResponse(
        Long id,
        String tripReference,
        Long vehicleId,
        String vehicleRegistration,
        Long driverId,
        String driverName,
        String driverLicenseNo,
        Long routeId,
        String routeName,
        TripStatus status,
        LocalDateTime plannedStart,
        LocalDateTime actualStart,
        LocalDateTime actualEnd,
        Long startOdometer,
        Long endOdometer,
        Long distanceKm

) {
    public static TripResponse from(Trip trip) {
        return new TripResponse(
                trip.getId(),
                trip.getTripReference(),
                trip.getVehicle().getId(),
                trip.getVehicle().getRegistration(),
                trip.getDriver().getId(),
                trip.getDriver().getName(),
                trip.getDriver().getLicenseInfo().maskedLicenseNo(),
                trip.getRoute().getId(),
                trip.getRoute().getName(),
                trip.getStatus(),
                trip.getPlannedStart(),
                trip.getActualStart(),
                trip.getActualEnd(),
                trip.getStartOdometer(),
                trip.getEndOdometer(),
                trip.getDistanceKm()

        );
    }
}
