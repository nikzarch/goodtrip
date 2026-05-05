package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import ru.goodtrip.entity.TripStatus;

@Schema(name = "TripDetailsResponse", description = "Saved trip with full plan and map data.")
public record TripDetailsResponse(
        UUID tripId,
        String ownerId,
        TripStatus status,
        TripConsultRequest request,
        TripPlan plan,
        MapPayload map,
        String aiModel,
        boolean needsClarification,
        List<String> clarifyingQuestions,
        Instant createdAt,
        Instant updatedAt) {
}
