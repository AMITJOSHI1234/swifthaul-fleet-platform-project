package com.swifthaul.trip.web.dto;

import com.swifthaul.trip.domain.Route;

import java.util.ArrayList;
import java.util.List;

public record RouteResponse(
        Long id,
        String name,
        String source,
        String destination,
        List<RouteStopResponse> stops
) {

    public static RouteResponse from(Route route) {

        List<RouteStopResponse> stopResponses = route.getStops()
                .stream()
                .map(RouteStopResponse::from)
                .toList();

        String source = route.getStops().isEmpty()
                ? null
                : route.getStops().getFirst().getPlace();

        String destination = route.getStops().isEmpty()
                ? null
                : route.getStops().getLast().getPlace();

        return new RouteResponse(
                route.getId(),
                route.getName(),
                source,
                destination,
                stopResponses
        );
    }
}
