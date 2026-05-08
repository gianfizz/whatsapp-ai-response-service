package com.example.whatsappairesponseservice.ai.openai;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.conversation.state.RequiredField;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.model.MessageAnalysis;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiReplyService {

    private final BeautyBotProperties properties;
    private final OpenAiResponseParser responseParser;
    private final OpenAiReplyRequestFactory requestFactory;

    public Optional<String> buildReply(
            ConversationSession session,
            MessageAnalysis analysis,
            BotDecision decision,
            RequiredField missingField
    ) {
        BeautyBotProperties.Ai ai = properties.getAi();

        if (!ai.isEnabled()) {
            return Optional.empty();
        }

        if (ai.getApiKey() == null || ai.getApiKey().isBlank()) {
            return Optional.empty();
        }

        try {
            RestClient restClient = createRestClient(ai);

            Map<String, Object> request = requestFactory.build(session, analysis, decision, missingField, ai.getModel());

            JsonNode response = restClient.post()
                    .uri("/responses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);

            return responseParser.extractText(response).flatMap(this::normalizeReply);
        } catch (Exception e) {
            log.warn("AI reply generation failed. Using backend fallback reply. Cause: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<String> normalizeReply(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? Optional.empty() : Optional.of(normalized);
    }

    private RestClient createRestClient(BeautyBotProperties.Ai ai) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        if (ai.getTimeoutSeconds() > 0) {
            int timeoutMillis = ai.getTimeoutSeconds() * 1000;
            requestFactory.setConnectTimeout(timeoutMillis);
            requestFactory.setReadTimeout(timeoutMillis);
        }

        return RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(ai.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + ai.getApiKey())
                .build();
    }
}
