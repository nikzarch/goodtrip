package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "LogoutRequest", description = "Refresh token revocation payload.")
public record LogoutRequest(
        @NotBlank
        String refreshToken) {
}
