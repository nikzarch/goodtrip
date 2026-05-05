package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

@Schema(name = "MapPayload", description = "Frontend-friendly map payload for rendering trip routes.")
public record MapPayload(
        List<MapWaypoint> waypoints,
        List<MapRouteSegment> segments,
        MapViewport viewport,
        Map<String, String> styleHints) {
}
