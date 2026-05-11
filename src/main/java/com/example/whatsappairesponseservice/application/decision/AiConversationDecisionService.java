package com.example.whatsappairesponseservice.application.decision;

import com.example.whatsappairesponseservice.ai.openai.OpenAiResponseParser;
import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.conversation.decision.ConversationContext;
import com.example.whatsappairesponseservice.conversation.decision.ConversationDecision;
import com.example.whatsappairesponseservice.conversation.decision.DecisionSource;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiConversationDecisionService implements ConversationDecisionService {

    private final BeautyBotProperties properties;
    private final ObjectMapper objectMapper;
    private final OpenAiResponseParser responseParser;

    @Override
    public ConversationDecision decide(ConversationContext context) {
        BeautyBotProperties.Ai ai = properties.getAi();
        if (!ai.isEnabled() || ai.getApiKey() == null || ai.getApiKey().isBlank()) {
            throw new IllegalStateException("AI decision is enabled but OPENAI_API_KEY is missing or AI is disabled");
        }

        try {
            JsonNode response = createRestClient(ai).post()
                    .uri("/responses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(buildRequest(context, ai.getModel()))
                    .retrieve()
                    .body(JsonNode.class);

            String text = responseParser.extractText(response)
                    .map(this::stripJsonFences)
                    .orElseThrow(() -> new IllegalStateException("AI response did not contain text"));

            ConversationDecision decision = objectMapper.readValue(text, ConversationDecision.class);
            decision.setSource(DecisionSource.AI);
            return decision;
        } catch (Exception e) {
            log.warn("AI conversation decision call failed. Cause: {}", e.getMessage());
            throw new IllegalStateException("AI conversation decision failed", e);
        }
    }

    private Map<String, Object> buildRequest(ConversationContext context, String model) throws JsonProcessingException {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("model", model);
        request.put("store", false);
        request.put("temperature", 0.2);
        request.put("instructions", buildInstructions());
        request.put("input", List.of(Map.of(
                "role", "user",
                "content", buildUserInput(context)
        )));
        return request;
    }

    private String buildInstructions() { // TODO revisar
        return String.join("\n",
                "Sos el motor de decision conversacional de un chatbot de WhatsApp para una clinica estetica.",
                "Tu tarea es interpretar el mensaje actual usando el contexto y devolver SOLO JSON valido.",
                "No uses markdown. No expliques fuera del JSON. No inventes datos.",
                "Cuando shouldBotReply sea true, el texto de reply debe tener tono serio, profesional y humano, como personal administrativo.",
                "No uses emojis, no uses signos de exclamacion y no uses el signo de apertura de interrogacion.",
                "Debes decidir el proximo estado conversacional, datos extraidos, acciones y la respuesta exacta a enviar si corresponde.",
                "El backend ejecutara y validara la decision; no incluyas texto fuera del objeto JSON."
        );
    }

    private String buildUserInput(ConversationContext context) throws JsonProcessingException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("clinic", context.getClinic());
        payload.put("botCapabilities", context.getBotCapabilities());
        payload.put("currentSession", context.getCurrentSession());
        payload.put("currentMessage", context.getCurrentMessage());
        payload.put("lastBotMessage", context.getLastBotMessage());
        payload.put("recentMessages", context.getRecentMessages());
        payload.put("allowedStates", context.getAllowedStates());
        payload.put("allowedIntents", context.getAllowedIntents());
        payload.put("requiredLeadFields", context.getRequiredLeadFields());
        payload.put("mandatoryRules", context.getMandatoryRules());
        payload.put("responseFormat", responseFormat());
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(payload);
    }

    private Map<String, Object> responseFormat() {
        Map<String, Object> extractedData = new LinkedHashMap<>();
        extractedData.put("customerName", "string or null");
        extractedData.put("treatmentInterest", "string or null");
        extractedData.put("firstTime", "boolean or null");
        extractedData.put("preferredTime", "string or null");
        extractedData.put("contactPreference", "HUMAN_CONTACT | SPECIFIC_TIME | null");

        Map<String, Object> format = new LinkedHashMap<>();
        format.put("intents", "array with one or more values from allowedIntents");
        format.put("nextState", "COLLECTING_DATA | READY_FOR_HUMAN | HUMAN_HANDOFF | CLOSED");
        format.put("nextWaitingForField", "TREATMENT | NAME | FIRST_TIME | PREFERRED_TIME | null");
        format.put("extractedData", extractedData);
        format.put("missingFields", "array of required fields still missing");
        format.put("requiresHuman", "boolean");
        format.put("shouldCreateLead", "boolean");
        format.put("shouldNotifyHuman", "boolean");
        format.put("shouldBotReply", "boolean");
        format.put("reply", "string or null. Exact text to send to the customer when shouldBotReply is true");
        format.put("summaryForHuman", "string or null. Short summary for advisor");
        format.put("decisionReason", "short explanation for logs");
        return format;
    }

    private String stripJsonFences(String text) {
        String normalized = text == null ? "" : text.trim();
        if (normalized.startsWith("```")) {
            normalized = normalized.replaceFirst("^```(?:json)?", "").trim();
            normalized = normalized.replaceFirst("```$", "").trim();
        }
        return normalized;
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
