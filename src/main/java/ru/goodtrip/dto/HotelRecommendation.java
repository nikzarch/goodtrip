package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "HotelRecommendation", description = "Hotel advice for the trip.")
public record HotelRecommendation(
        String area,
        String why,
        String priceLevel,
        String bookingTips,
        String note) {
}
