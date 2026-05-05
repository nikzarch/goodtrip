package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name = "TripPlan", description = "Structured travel plan.")
public record TripPlan(
        String title,
        String destination,
        String summary,
        String routeSummary,
        List<ItineraryDay> itinerary,
        List<HotelRecommendation> hotelRecommendations,
        List<DocumentItem> documentChecklist,
        List<String> packingTips) {
}
