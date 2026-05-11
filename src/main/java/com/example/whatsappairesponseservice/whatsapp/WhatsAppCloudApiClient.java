package com.example.whatsappairesponseservice.whatsapp;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppCloudApiClient {

    private final BeautyBotProperties properties;

    public WhatsAppSendResult sendTextMessage(String toPhoneNumber, String body) {
        BeautyBotProperties.Whatsapp whatsapp = properties.getWhatsapp();
        if (!whatsapp.isEnabled()) {
            return WhatsAppSendResult.DISABLED;
        }

        if (isBlank(whatsapp.getAccessToken()) || isBlank(whatsapp.getPhoneNumberId())) {
            log.warn("WhatsApp enabled but access-token or phone-number-id is missing. Outbound message skipped.");
            return WhatsAppSendResult.NOT_CONFIGURED;
        }

        if (isBlank(toPhoneNumber) || isBlank(body)) {
            return WhatsAppSendResult.INVALID_INPUT;
        }

        try {
            RestClient restClient = RestClient.builder()
                    .baseUrl(whatsapp.getBaseUrl())
                    .defaultHeader("Authorization", "Bearer " + whatsapp.getAccessToken())
                    .build();

            restClient.post()
                    .uri("/{phoneNumberId}/messages", whatsapp.getPhoneNumberId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(buildTextMessagePayload(toPhoneNumber, body))
                    .retrieve()
                    .toBodilessEntity();
            return WhatsAppSendResult.SENT;
        } catch (Exception e) {
            log.warn("Failed to send outbound WhatsApp message to {}. Cause: {}", toPhoneNumber, e.getMessage());
            return WhatsAppSendResult.FAILED;
        }
    }

    public boolean isConfigured() {
        BeautyBotProperties.Whatsapp whatsapp = properties.getWhatsapp();
        return whatsapp.isEnabled()
                && !isBlank(whatsapp.getAccessToken())
                && !isBlank(whatsapp.getPhoneNumberId());
    }

    private Map<String, Object> buildTextMessagePayload(String toPhoneNumber, String body) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("recipient_type", "individual");
        payload.put("to", toPhoneNumber);
        payload.put("type", "text");
        payload.put("text", Map.of(
                "preview_url", false,
                "body", body
        ));
        return payload;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}


