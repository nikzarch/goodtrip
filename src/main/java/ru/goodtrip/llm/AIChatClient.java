package ru.goodtrip.llm;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ru.goodtrip.dto.ai.AIChatCompletionRequest;
import ru.goodtrip.dto.ai.AIChatCompletionResponse;

@Component
@RequiredArgsConstructor
public class AIChatClient {

    private final RestClient aiRestClient;

    public AIChatCompletionResponse complete(AIChatCompletionRequest request) {
        return aiRestClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AIChatCompletionResponse.class);
    }
}
