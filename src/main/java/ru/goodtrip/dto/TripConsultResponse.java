package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import ru.goodtrip.entity.TripStatus;

@Schema(name = "TripConsultResponse", description = "Saved consultation result and AI-generated travel plan.")
public record TripConsultResponse(
        UUID tripId,
        String ownerId,
        TripStatus status,
        boolean needsClarification,
        List<String> clarifyingQuestions,
        TripPlan plan,
        MapPayload map,
        String aiModel,
        Instant createdAt) {
}
