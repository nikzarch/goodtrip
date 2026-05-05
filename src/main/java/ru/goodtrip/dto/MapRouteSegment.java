package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name = "MapRouteSegment", description = "A route segment between waypoints.")
public record MapRouteSegment(
        String id,
        String fromWaypointId,
        String toWaypointId,
        String kind,
        List<MapPoint> coordinates,
        String colorHint) {
}
