package com.example.whatsappairesponseservice.application.support;

import com.example.whatsappairesponseservice.application.exception.InvalidChatMessageException;
import com.example.whatsappairesponseservice.conversation.model.ChatMessage;
import org.springframework.stereotype.Service;

@Service
public class ChatMessageValidator {

    public void validateNormalized(ChatMessage message) {
        if (message == null || isBlank(message.getPhoneNumber())) {
            throw new InvalidChatMessageException("phoneNumber invalido");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
