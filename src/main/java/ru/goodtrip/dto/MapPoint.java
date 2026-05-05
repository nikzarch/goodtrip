package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "MapPoint", description = "Coordinate pair for a route line.")
public record MapPoint(
        Double lat,
        Double lng) {
}
