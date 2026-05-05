package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;
import ru.goodtrip.entity.UserRole;

@Schema(name = "UserProfileResponse", description = "Authenticated user profile.")
public record UserProfileResponse(
        UUID userId,
        String email,
        String fullName,
        UserRole role,
        Instant createdAt) {
}
