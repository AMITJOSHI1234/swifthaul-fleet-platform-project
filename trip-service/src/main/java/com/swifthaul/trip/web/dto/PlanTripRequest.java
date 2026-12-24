package com.swifthaul.trip.web.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record PlanTripRequest(
        @NotNull
        @Positive
        Long vehicleId,

        @NotNull
        @Positive
        Long driverId,

        @NotNull
        @Positive
        Long routeId,

        @NotNull
        @Future
        LocalDateTime plannedStart
) {
}
