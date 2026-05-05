package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "RefreshRequest", description = "Refresh token payload.")
public record RefreshRequest(
        @NotBlank
        String refreshToken) {
}
