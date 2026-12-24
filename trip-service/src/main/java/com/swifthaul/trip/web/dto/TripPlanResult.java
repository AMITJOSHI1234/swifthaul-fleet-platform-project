package com.swifthaul.trip.web.dto;

import com.swifthaul.trip.domain.Trip;

public record TripPlanResult(
        Trip trip,
        boolean created
) {
}
