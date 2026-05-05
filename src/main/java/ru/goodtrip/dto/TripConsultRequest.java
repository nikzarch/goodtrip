package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

@Schema(name = "TripConsultRequest", description = "User request for a trip consultation.")
public record TripConsultRequest(
        @NotBlank
        @Size(max = 4000)
        @Schema(example = "Хочу съездить в Японию на 7 дней, люблю еду, храмы и современные районы. Подбери маршрут, отель и документы.")
        String userMessage,

        @Size(max = 120)
        @Schema(example = "Japan")
        String destination,

        @Schema(example = "2026-10-10")
        LocalDate startDate,

        @Schema(example = "2026-10-17")
        LocalDate endDate,

        @Schema(example = "2")
        Integer travelers,

        @Size(max = 100)
        @Schema(example = "Russia")
        String nationality,

        @Size(max = 30)
        @Schema(example = "medium")
        String budgetLevel,

        List<String> interests,

        List<String> constraints,

        @Size(max = 10)
        @Schema(example = "ru")
        String language) {
}
