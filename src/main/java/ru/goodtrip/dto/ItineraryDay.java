package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name = "ItineraryDay", description = "One day in the route list.")
public record ItineraryDay(
        int day,
        String title,
        String morning,
        String afternoon,
        String evening,
        String notes,
        List<String> places) {
}
