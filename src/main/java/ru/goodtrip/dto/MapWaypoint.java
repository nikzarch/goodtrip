package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "MapWaypoint", description = "A single waypoint that the frontend can render as a marker.")
public record MapWaypoint(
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
