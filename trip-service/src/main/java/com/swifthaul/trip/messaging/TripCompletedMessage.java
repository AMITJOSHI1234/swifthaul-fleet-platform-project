package com.swifthaul.trip.messaging;

import java.time.LocalDateTime;

public record TripCompletedMessage(
        String messageId,
        Long tripId,
        Long vehicleId,
        String registration,
        long distanceKm,
        LocalDateTime completedAt
) {
}
