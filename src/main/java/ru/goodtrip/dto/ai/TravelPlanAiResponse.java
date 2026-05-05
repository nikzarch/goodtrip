package ru.goodtrip.dto.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TravelPlanAiResponse(
        boolean needsClarification,
        List<String> clarifyingQuestions,
        String title,
        String destination,
        String summary,
        String routeSummary,
        List<Day> itinerary,
        List<Hotel> hotelRecommendations,
        List<Document> documentChecklist,
        List<String> packingTips,
        MapData map) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Day(int day, String title, String morning, String afternoon, String evening, String notes, List<String> places) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Hotel(String area, String why, String priceLevel, String bookingTips, String note) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Document(String name, boolean required, String description) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MapData(
            List<Waypoint> waypoints,
            List<Segment> segments,
            Viewport viewport,
            Map<String, String> styleHints) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Waypoint(
            String id,
            String label,
            String kind,
            Double lat,
            Double lng,
            Integer dayIndex,
            Integer order,
            String tooltip,
            String icon) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Segment(
            String id,
            String fromWaypointId,
            String toWaypointId,
            String kind,
            List<Point> coordinates,
            String colorHint) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Point(Double lat, Double lng) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Viewport(Double centerLat, Double centerLng, Double zoom, Double northLat, Double southLat, Double eastLng, Double westLng) {
    }
}
