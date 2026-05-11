package com.example.whatsappairesponseservice.whatsapp;

import com.example.whatsappairesponseservice.application.exception.InvalidChatMessageException;
import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.conversation.model.ChatMessage;
import com.example.whatsappairesponseservice.conversation.model.ChatResult;
import com.example.whatsappairesponseservice.application.ChatService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppWebhookService {
    private static final String CHANNEL_WHATSAPP = "WHATSAPP";
    private final BeautyBotProperties properties;
    private final ChatService chatService;
    private final WhatsAppWebhookParser webhookParser;
    private final WhatsAppCloudApiClient cloudApiClient;
    private final WhatsAppWebhookSignatureValidator signatureValidator;
    private final ObjectMapper objectMapper;

    public boolean isValidSignature(String rawPayload, String signatureHeader) {
        BeautyBotProperties.Whatsapp whatsapp = properties.getWhatsapp();
        if (!whatsapp.isEnabled()) {
            return true;
        }
        return signatureValidator.isValid(rawPayload, signatureHeader, whatsapp.getAppSecret());
    }

    public int processWebhook(String rawPayload) {
        if (!properties.getWhatsapp().isEnabled()) {
            return 0;
        }

        JsonNode payload = parsePayload(rawPayload);
        if (payload == null) {
            return 0;
        }

        List<WhatsAppInboundMessage> inboundMessages = webhookParser.extractInboundMessages(payload);
        for (WhatsAppInboundMessage inbound : inboundMessages) {
            ChatMessage request = ChatMessage.builder()
                    .phoneNumber(inbound.getFromPhone())
                    .message(inbound.getTextBody())
                    .channel(CHANNEL_WHATSAPP)
                    .externalMessageId(inbound.getMessageId())
                    .build();

            try {
                ChatResult response = chatService.handleMessage(request);
                if (response != null && !isBlank(response.getReply())) {
                    WhatsAppSendResult sendResult = cloudApiClient.sendTextMessage(inbound.getFromPhone(), response.getReply());
                    if (sendResult != WhatsAppSendResult.SENT) {
                        log.warn("Outbound WhatsApp reply not sent. from={}, messageId={}, result={}",
                                inbound.getFromPhone(), inbound.getMessageId(), sendResult);
                    }
                }
            } catch (InvalidChatMessageException ex) {
                log.warn("Ignored inbound WhatsApp message with invalid payload. from={}, messageId={}",
                        inbound.getFromPhone(), inbound.getMessageId());
            }
        }

        if (!inboundMessages.isEmpty()) {
            log.info("Processed {} inbound WhatsApp messages.", inboundMessages.size());
        }
        return inboundMessages.size();
    }

    private JsonNode parsePayload(String rawPayload) {
        try {
            return objectMapper.readTree(rawPayload);
        } catch (Exception e) {
            log.warn("Invalid WhatsApp webhook payload. Cause: {}", e.getMessage());
            return null;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

}

