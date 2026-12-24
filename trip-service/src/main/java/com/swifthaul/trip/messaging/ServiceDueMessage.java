package com.swifthaul.trip.messaging;

public record ServiceDueMessage(
        String messageId,
        Long vehicleId,
        String registration,
        long dueAtKm
) {
}
