package ru.goodtrip.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AIChatCompletionRequest(
        String model,
        List<AIChatMessage> messages,
        Double temperature,
        @JsonProperty("max_tokens") Integer maxTokens) {
}
