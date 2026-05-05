package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;
import ru.goodtrip.entity.TripStatus;

@Schema(name = "TripSummaryResponse", description = "Short saved trip summary.")
public record TripSummaryResponse(
        UUID tripId,
        String ownerId,
        String title,
        String destination,
        TripStatus status,
        Instant createdAt,
        Instant updatedAt) {
}
