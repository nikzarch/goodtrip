package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "MapViewport", description = "Suggested map camera.")
public record MapViewport(
        Double centerLat,
        Double centerLng,
        Double zoom,
        Double northLat,
        Double southLat,
        Double eastLng,
        Double westLng) {
}
