package com.swifthaul.trip.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CompleteTripRequest(
        @NotNull
        @PositiveOrZero
        Long endOdometer
) {
}
