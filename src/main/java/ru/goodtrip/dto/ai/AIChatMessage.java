package ru.goodtrip.dto.ai;


public record AIChatMessage(
        String role,
        String content) {

    public static AIChatMessage system(String content) {
        return new AIChatMessage("system", content);
    }

    public static AIChatMessage user(String content) {
        return new AIChatMessage("user", content);
    }
}
