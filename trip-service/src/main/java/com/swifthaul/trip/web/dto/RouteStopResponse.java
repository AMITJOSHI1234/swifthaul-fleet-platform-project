package com.swifthaul.trip.web.dto;

import com.swifthaul.trip.domain.RouteStop;

public record RouteStopResponse(
        Long id,
        String place,
        Integer stopOrder,
        Integer distanceFromPreviousKm
) {

    public static RouteStopResponse from(RouteStop stop) {
        return new RouteStopResponse(
                stop.getId(),
                stop.getPlace(),
                stop.getStopOrder(),
                stop.getDistanceFromPreviousKm()
        );
    }
}
