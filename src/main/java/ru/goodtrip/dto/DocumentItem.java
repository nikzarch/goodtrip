package ru.goodtrip.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DocumentItem", description = "Document checklist item.")
public record DocumentItem(
        String name,
        boolean required,
        String description) {
}
