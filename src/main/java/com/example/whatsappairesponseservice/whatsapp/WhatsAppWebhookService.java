package com.example.whatsappairesponseservice.whatsapp;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.model.ChatMessage;
import com.example.whatsappairesponseservice.model.ChatResult;
import com.example.whatsappairesponseservice.service.ChatService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppWebhookService {

    private final BeautyBotProperties properties;
    private final ChatService chatService;
    private final WhatsAppWebhookParser webhookParser;
    private final WhatsAppCloudApiClient cloudApiClient;

    public int processWebhook(JsonNode payload) {
        if (!properties.getWhatsapp().isEnabled()) {
            return 0;
        }

        List<WhatsAppInboundMessage> inboundMessages = webhookParser.extractInboundMessages(payload);
        for (WhatsAppInboundMessage inbound : inboundMessages) {
            ChatMessage request = ChatMessage.builder()
                    .phoneNumber(inbound.fromPhone())
                    .message(inbound.textBody())
                    .build();

            ChatResult response = chatService.handleMessage(request);
            if (response != null && !isBlank(response.getReply())) {
                cloudApiClient.sendTextMessage(inbound.fromPhone(), response.getReply());
            }
        }

        if (!inboundMessages.isEmpty()) {
            log.info("Processed {} inbound WhatsApp messages.", inboundMessages.size());
        }
        return inboundMessages.size();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
